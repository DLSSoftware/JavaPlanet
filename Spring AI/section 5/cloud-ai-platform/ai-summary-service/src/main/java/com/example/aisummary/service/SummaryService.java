package com.example.aisummary.service;

import com.example.aisummary.entity.SummaryRecord;
import com.example.aisummary.repository.SummaryRecordRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SummaryService {

    private final ChatClient chatClient;
    private final SummaryRecordRepository repository;

    public SummaryService(ChatClient.Builder builder, SummaryRecordRepository repository) {
        this.chatClient = builder
                .defaultSystem("Summarize the text given by the user in at most three sentences. "
                        + "Return only the summary.")
                .build();
        this.repository = repository;
    }

    public SummaryRecord summarize(String text) {
        String summary;
        try {
            summary = chatClient.prompt().user(text).call().content();
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI call failed: " + ex.getMessage());
        }

        SummaryRecord record = new SummaryRecord();
        record.setOriginalText(text);
        record.setSummary(summary);
        record.setPodName(podName());
        return repository.save(record);
    }

    public List<SummaryRecord> history() {
        return repository.findTop20ByOrderByCreatedAtDesc();
    }

    public Map<String, String> info() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("service", "ai-summary-service");
        map.put("pod", podName());
        return map;
    }

    private String podName() {
        String host = System.getenv("HOSTNAME");
        return host == null ? "local" : host;
    }
}
