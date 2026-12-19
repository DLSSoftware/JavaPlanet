package com.example.knowledge.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.stereotype.Service;

import com.example.knowledge.entity.KnowledgeArticle;
import com.example.knowledge.repository.KnowledgeArticleRepository;

// Hybrid Search = Vector (semantic) search + Keyword search (MySQL), merged with Reciprocal Rank Fusion
@Service
public class HybridSearchService {

    private static final int RRF_K = 60;

    // One search result: the article, its fusion score and (later) its rerank score
    public record Candidate(KnowledgeArticle article, double rrfScore, int rerankScore) {
    }

    private final SimpleVectorStore vectorStore;
    private final KnowledgeArticleRepository articleRepository;

    public HybridSearchService(SimpleVectorStore vectorStore, KnowledgeArticleRepository articleRepository) {
        this.vectorStore = vectorStore;
        this.articleRepository = articleRepository;
    }

    public List<Candidate> search(List<String> queries, String department, boolean hybrid, int limit) {
        Map<Long, Double> scores = new HashMap<>();

        for (String query : queries) {
            addRrf(scores, vectorSearch(query, department));
            if (hybrid) {
                addRrf(scores, keywordSearch(query, department));
            }
        }

        List<Long> topIds = scores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .toList();

        Map<Long, KnowledgeArticle> byId = articleRepository.findAllById(topIds).stream()
                .collect(Collectors.toMap(KnowledgeArticle::getId, a -> a));

        List<Candidate> result = new ArrayList<>();
        for (Long id : topIds) {
            KnowledgeArticle article = byId.get(id);
            if (article != null) {
                result.add(new Candidate(article, scores.get(id), 0));
            }
        }
        return result;
    }

    // Reciprocal Rank Fusion: better rank in any list = higher score
    private void addRrf(Map<Long, Double> scores, List<Long> rankedIds) {
        for (int i = 0; i < rankedIds.size(); i++) {
            scores.merge(rankedIds.get(i), 1.0 / (RRF_K + i + 1), Double::sum);
        }
    }

    // Semantic search: finds articles with similar MEANING
    private List<Long> vectorSearch(String query, String department) {
        SearchRequest.Builder builder = SearchRequest.builder().query(query).topK(5);
        if (department != null && !department.isBlank()) {
            builder.filterExpression("department == '" + department.replace("'", "") + "'");
        }
        return vectorStore.similaritySearch(builder.build()).stream()
                .map(d -> Long.valueOf(d.getId()))
                .toList();
    }

    // Keyword search: finds articles that contain the exact WORDS (codes, names, ids)
    private List<Long> keywordSearch(String query, String department) {
        Set<String> terms = Arrays.stream(query.toLowerCase().split("\\W+"))
                .filter(t -> t.length() > 3)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        Map<Long, Integer> hits = new HashMap<>();
        for (String term : terms) {
            for (KnowledgeArticle a : articleRepository
                    .findByTitleContainingIgnoreCaseOrContentContainingIgnoreCase(term, term)) {
                if (department == null || department.isBlank() || department.equalsIgnoreCase(a.getDepartment())) {
                    hits.merge(a.getId(), 1, Integer::sum);
                }
            }
        }
        return hits.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(5)
                .map(Map.Entry::getKey)
                .toList();
    }
}
