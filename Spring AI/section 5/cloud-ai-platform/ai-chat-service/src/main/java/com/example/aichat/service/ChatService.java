package com.example.aichat.service;

import com.example.aichat.entity.ChatRecord;
import com.example.aichat.repository.ChatRecordRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private final ChatRecordRepository repository;

    public ChatService(ChatClient.Builder builder, ChatRecordRepository repository) {
        this.chatClient = builder
                .defaultSystem("You are a helpful assistant. Keep answers short and clear.")
                .build();
        this.repository = repository;
    }

    public ChatRecord ask(String question) {
        String answer;
        try {
            answer = chatClient.prompt().user(question).call().content();
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI call failed: " + ex.getMessage());
        }

        ChatRecord record = new ChatRecord();
        record.setQuestion(question);
        record.setAnswer(answer);
        record.setPodName(podName());
        return repository.save(record);
    }

    public List<ChatRecord> history() {
        return repository.findTop20ByOrderByCreatedAtDesc();
    }

    // Shows which container / pod answered. In Kubernetes this is the pod name.
    public Map<String, String> info() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("service", "ai-chat-service");
        map.put("pod", podName());
        return map;
    }

    private String podName() {
        String host = System.getenv("HOSTNAME");
        return host == null ? "local" : host;
    }
}
