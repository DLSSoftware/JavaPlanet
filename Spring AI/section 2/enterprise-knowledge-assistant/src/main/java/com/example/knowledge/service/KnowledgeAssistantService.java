package com.example.knowledge.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import com.example.knowledge.entity.SearchLog;
import com.example.knowledge.repository.SearchLogRepository;
import com.example.knowledge.service.HybridSearchService.Candidate;

@Service
public class KnowledgeAssistantService {

    private static final String SYSTEM_PROMPT = """
            You are an Enterprise Knowledge Discovery Assistant.
            Answer the question using ONLY the context below.
            Mention the article title in square brackets, for example [Leave Policy], after each fact.
            If the answer is not in the context, say: "I could not find this in the knowledge base."

            CONTEXT:
            %s
            """;

    private final QueryTransformService queryTransformService;
    private final HybridSearchService hybridSearchService;
    private final RerankService rerankService;
    private final SearchLogRepository searchLogRepository;
    private final ChatClient chatClient;

    public KnowledgeAssistantService(QueryTransformService queryTransformService,
                                     HybridSearchService hybridSearchService,
                                     RerankService rerankService,
                                     SearchLogRepository searchLogRepository,
                                     ChatClient.Builder builder) {
        this.queryTransformService = queryTransformService;
        this.hybridSearchService = hybridSearchService;
        this.rerankService = rerankService;
        this.searchLogRepository = searchLogRepository;
        this.chatClient = builder.build();
    }

    public Map<String, Object> ask(String question, String department,
                                   boolean hybrid, boolean transform, boolean rerank) {

        // 1. Query Transformation
        Set<String> queries = new LinkedHashSet<>();
        queries.add(question);
        if (transform) {
            queries.add(queryTransformService.rewrite(question));
            queries.addAll(queryTransformService.variants(question));
        }

        // 2. Hybrid Search (vector + keyword + RRF)
        List<Candidate> candidates = hybridSearchService.search(new ArrayList<>(queries), department, hybrid, 6);

        // 3. Reranking
        List<Candidate> ordered = rerank ? rerankService.rerank(question, candidates) : candidates;
        List<Candidate> top = ordered.stream().limit(3).toList();

        // 4. Generation
        String answer;
        if (top.isEmpty()) {
            answer = "I could not find this in the knowledge base.";
        } else {
            String context = top.stream()
                    .map(c -> "[" + c.article().getTitle() + "] " + c.article().getContent())
                    .collect(Collectors.joining("\n\n"));
            answer = chatClient.prompt()
                    .system(String.format(SYSTEM_PROMPT, context))
                    .user(question)
                    .call()
                    .content();
        }

        searchLogRepository.save(new SearchLog(question, String.join(" | ", queries), answer));

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("question", question);
        response.put("searchQueries", queries);
        response.put("candidatesBeforeRerank", view(candidates));
        response.put("finalSources", view(top));
        response.put("answer", answer);
        return response;
    }

    public List<SearchLog> logs() {
        return searchLogRepository.findAllByOrderByCreatedAtDesc();
    }

    private List<Map<String, Object>> view(List<Candidate> list) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Candidate c : list) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", c.article().getId());
            row.put("title", c.article().getTitle());
            row.put("department", c.article().getDepartment());
            row.put("rrfScore", Math.round(c.rrfScore() * 10000) / 10000.0);
            row.put("rerankScore", c.rerankScore());
            result.add(row);
        }
        return result;
    }
}
