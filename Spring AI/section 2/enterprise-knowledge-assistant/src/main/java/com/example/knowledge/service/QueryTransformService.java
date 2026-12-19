package com.example.knowledge.service;

import java.util.Arrays;
import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

// Query Transformation: Rewrite + Multi-Query expansion
@Service
public class QueryTransformService {

    private final ChatClient chatClient;

    public QueryTransformService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    // Turns a casual question into a short keyword-rich search query
    public String rewrite(String question) {
        String reply = chatClient.prompt()
                .system("Rewrite the user's question as a short, clear, keyword-rich search query "
                        + "for an enterprise knowledge base. Reply with ONLY the query.")
                .user(question)
                .call()
                .content();
        return (reply == null || reply.isBlank()) ? question : reply.trim();
    }

    // Creates 2 more queries with the same meaning but different words (synonyms)
    public List<String> variants(String question) {
        String reply = chatClient.prompt()
                .system("Write 2 different search queries that have the same meaning as the user's question, "
                        + "using different words (synonyms). One query per line. No numbering, no extra text.")
                .user(question)
                .call()
                .content();
        if (reply == null) {
            return List.of();
        }
        return Arrays.stream(reply.split("\\R"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .limit(2)
                .toList();
    }
}
