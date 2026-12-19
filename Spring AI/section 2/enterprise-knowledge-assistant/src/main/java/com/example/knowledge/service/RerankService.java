package com.example.knowledge.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import com.example.knowledge.service.HybridSearchService.Candidate;

// Reranking: the LLM reads the question and each candidate and gives a 0-10 relevance score
@Service
public class RerankService {

    private final ChatClient chatClient;

    public RerankService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public List<Candidate> rerank(String question, List<Candidate> candidates) {
        if (candidates.size() < 2) {
            return candidates;
        }

        StringBuilder passages = new StringBuilder();
        for (int i = 0; i < candidates.size(); i++) {
            String content = candidates.get(i).article().getContent();
            if (content.length() > 500) {
                content = content.substring(0, 500);
            }
            passages.append(i + 1).append(". ")
                    .append(candidates.get(i).article().getTitle()).append(": ")
                    .append(content).append("\n");
        }

        String reply = chatClient.prompt()
                .system("You are a relevance judge. Rate how well each passage answers the question, "
                        + "from 0 (irrelevant) to 10 (perfect answer). "
                        + "Reply with ONLY comma-separated numbers, one per passage, in the same order. Example: 8,2,9")
                .user("Question: " + question + "\n\nPassages:\n" + passages)
                .call()
                .content();

        try {
            String[] parts = (reply == null ? "" : reply).replaceAll("[^0-9,]", "").split(",");
            if (parts.length != candidates.size()) {
                return candidates;
            }
            List<Candidate> ranked = new ArrayList<>();
            for (int i = 0; i < parts.length; i++) {
                Candidate c = candidates.get(i);
                ranked.add(new Candidate(c.article(), c.rrfScore(), Integer.parseInt(parts[i])));
            }
            ranked.sort(Comparator.<Candidate>comparingInt(Candidate::rerankScore).reversed());
            return ranked;
        } catch (NumberFormatException e) {
            return candidates; // if the LLM answers in a different format, keep the original order
        }
    }
}
