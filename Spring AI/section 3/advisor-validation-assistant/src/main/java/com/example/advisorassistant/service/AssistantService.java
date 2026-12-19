package com.example.advisorassistant.service;

import com.example.advisorassistant.entity.AdvisorLog;
import com.example.advisorassistant.repository.AdvisorLogRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class AssistantService {

    private final ChatClient chatClient;
    private final AdvisorLogRepository logRepository;

    public AssistantService(ChatClient.Builder builder,
                            RequestInterceptorAdvisor requestInterceptorAdvisor,
                            ResponseValidationAdvisor responseValidationAdvisor,
                            AdvisorLogRepository logRepository) {
        // Advisor chain (by order): SimpleLogger -> RequestInterceptor -> ResponseValidation -> model
        this.chatClient = builder
                .defaultSystem("You are a helpful AI assistant. Answer clearly and briefly.")
                .defaultAdvisors(new SimpleLoggerAdvisor(), requestInterceptorAdvisor, responseValidationAdvisor)
                .build();
        this.logRepository = logRepository;
    }

    public AdvisorLog ask(String message) {
        String requestId = UUID.randomUUID().toString();

        chatClient.prompt()
                .user(message == null ? "" : message)
                .advisors(a -> a.param("requestId", requestId))   // reaches the advisors through the context
                .call()
                .content();

        return logRepository.findByRequestId(requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Audit log missing"));
    }

    public List<AdvisorLog> logs() {
        return logRepository.findAllByOrderByIdDesc();
    }

    public AdvisorLog log(String requestId) {
        return logRepository.findByRequestId(requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found: " + requestId));
    }
}
