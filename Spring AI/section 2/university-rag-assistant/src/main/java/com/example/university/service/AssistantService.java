package com.example.university.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.university.entity.QuestionLog;
import com.example.university.repository.QuestionLogRepository;

@Service
public class AssistantService {

    private static final String NOT_FOUND =
            "I could not find this in the university documents. Please contact the Academic Office.";

    // Domain-specific prompt: strict rules for university syllabus and regulation questions
    private static final String SYSTEM_PROMPT = """
            You are the University Syllabus and Regulations AI Assistant.
            Follow these rules strictly:
            1. Use ONLY the numbered sources given below. Never use outside knowledge.
            2. After every fact, add the source number in square brackets, for example [1] or [2][3].
            3. Never invent marks, credits, fees, dates, percentages or rules.
            4. If sources are from different academic years, mention the academic year with each answer.
            5. If the answer is not in the sources, reply exactly: "%s"
            6. Keep the answer short and in simple English.

            SOURCES:
            %s
            """;

    private static final Pattern CITATION = Pattern.compile("\\[(\\d+)\\]");

    private final ChatClient chatClient;
    private final SimpleVectorStore vectorStore;
    private final QuestionLogRepository questionLogRepository;
    private final int topK;
    private final double similarityThreshold;

    public AssistantService(ChatClient.Builder builder,
                            SimpleVectorStore vectorStore,
                            QuestionLogRepository questionLogRepository,
                            @Value("${app.top-k}") int topK,
                            @Value("${app.similarity-threshold}") double similarityThreshold) {
        this.chatClient = builder.build();
        this.vectorStore = vectorStore;
        this.questionLogRepository = questionLogRepository;
        this.topK = topK;
        this.similarityThreshold = similarityThreshold;
    }

    public Map<String, Object> ask(String question, String documentType, String courseCode, String academicYear) {

        // 1. Retrieve: domain filters (type / course / year) + similarity search
        SearchRequest.Builder search = SearchRequest.builder()
                .query(question)
                .topK(topK)
                .similarityThreshold(similarityThreshold);
        String filter = buildFilter(documentType, courseCode, academicYear);
        if (!filter.isEmpty()) {
            search.filterExpression(filter);
        }
        List<Document> hits = vectorStore.similaritySearch(search.build());

        String answer;
        List<Map<String, Object>> citations = new ArrayList<>();

        if (hits.isEmpty()) {
            answer = NOT_FOUND;
        } else {
            // 2. Augment: number every chunk so the LLM can cite it as [1], [2] ...
            StringBuilder sources = new StringBuilder();
            for (int i = 0; i < hits.size(); i++) {
                Document d = hits.get(i);
                Map<String, Object> m = d.getMetadata();
                sources.append("[").append(i + 1).append("] ")
                        .append(m.get("title")).append(" | ").append(m.get("documentType"))
                        .append(" | Course: ").append(m.get("courseCode"))
                        .append(" | Year: ").append(m.get("academicYear"))
                        .append(" | Page: ").append(page(m)).append("\n")
                        .append(d.getText()).append("\n\n");
            }

            // 3. Generate
            answer = chatClient.prompt()
                    .system(String.format(SYSTEM_PROMPT, NOT_FOUND, sources))
                    .user(question)
                    .call()
                    .content();

            // 4. Citations: return only the sources that the answer really used
            Set<Integer> used = new TreeSet<>();
            Matcher matcher = CITATION.matcher(answer == null ? "" : answer);
            while (matcher.find()) {
                int number = Integer.parseInt(matcher.group(1));
                if (number >= 1 && number <= hits.size()) {
                    used.add(number);
                }
            }
            for (int number : used) {
                Document d = hits.get(number - 1);
                Map<String, Object> m = d.getMetadata();
                Map<String, Object> citation = new LinkedHashMap<>();
                citation.put("number", number);
                citation.put("document", m.get("title"));
                citation.put("documentType", m.get("documentType"));
                citation.put("courseCode", m.get("courseCode"));
                citation.put("academicYear", m.get("academicYear"));
                citation.put("page", page(m));
                citation.put("snippet", snippet(d.getText()));
                citations.add(citation);
            }
        }

        String cited = citations.stream()
                .map(c -> c.get("document") + " (page " + c.get("page") + ")")
                .collect(Collectors.joining("; "));
        questionLogRepository.save(new QuestionLog(question, answer, cited));

        Map<String, Object> filters = new LinkedHashMap<>();
        filters.put("documentType", documentType);
        filters.put("courseCode", courseCode);
        filters.put("academicYear", academicYear);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("question", question);
        response.put("filtersApplied", filters);
        response.put("answer", answer);
        response.put("citations", citations);
        response.put("retrievedChunks", hits.size());
        return response;
    }

    public List<QuestionLog> history() {
        return questionLogRepository.findAllByOrderByAskedAtDesc();
    }

    private String buildFilter(String documentType, String courseCode, String academicYear) {
        List<String> parts = new ArrayList<>();
        if (has(documentType)) {
            parts.add("documentType == '" + clean(documentType).toUpperCase() + "'");
        }
        if (has(courseCode)) {
            parts.add("courseCode == '" + clean(courseCode).toUpperCase() + "'");
        }
        if (has(academicYear)) {
            parts.add("academicYear == '" + clean(academicYear) + "'");
        }
        return String.join(" && ", parts);
    }

    private boolean has(String value) {
        return value != null && !value.isBlank();
    }

    private String clean(String value) {
        return value.trim().replace("'", "");
    }

    private String page(Map<String, Object> metadata) {
        Object page = metadata.get("page_number");
        return page == null ? "?" : String.valueOf(page);
    }

    private String snippet(String text) {
        String oneLine = text.replaceAll("\\s+", " ").trim();
        return oneLine.length() > 180 ? oneLine.substring(0, 180) + "..." : oneLine;
    }
}
