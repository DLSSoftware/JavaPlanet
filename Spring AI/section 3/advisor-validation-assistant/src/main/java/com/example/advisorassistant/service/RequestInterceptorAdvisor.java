package com.example.advisorassistant.service;

import com.example.advisorassistant.entity.AdvisorLog;
import com.example.advisorassistant.repository.AdvisorLogRepository;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * Custom advisor #1 - REQUEST INTERCEPTION.
 * Runs BEFORE the model is called. It checks the user message, writes the audit row,
 * and can stop the call completely by throwing an exception.
 */
@Component
public class RequestInterceptorAdvisor implements CallAdvisor {

    private static final int MAX_MESSAGE_LENGTH = 500;
    private static final String INJECTION_PHRASE = "ignore previous instructions";

    private final AdvisorLogRepository logRepository;

    public RequestInterceptorAdvisor(AdvisorLogRepository logRepository) {
        this.logRepository = logRepository;
    }

    @Override
    public String getName() {
        return "RequestInterceptorAdvisor";
    }

    @Override
    public int getOrder() {
        return 10; // lower number = runs earlier on the way in
    }

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
        String requestId = String.valueOf(request.context().get("requestId"));
        String message = request.prompt().getUserMessage().getText();

        AdvisorLog log = new AdvisorLog(requestId, message);
        String problem = checkMessage(message);

        if (problem != null) {                       // 1) intercept and BLOCK
            log.setInputStatus("BLOCKED");
            log.setValidationReason(problem);
            logRepository.save(log);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, problem);
        }

        log.setInputStatus("ALLOWED");               // 2) allow and continue the chain
        logRepository.save(log);

        long start = System.currentTimeMillis();
        ChatClientResponse response = chain.nextCall(request);
        long latency = System.currentTimeMillis() - start;

        // 3) response came back through this advisor - record the time taken
        logRepository.findByRequestId(requestId).ifPresent(saved -> {
            saved.setLatencyMs(latency);
            logRepository.save(saved);
        });
        return response;
    }

    private String checkMessage(String message) {
        if (message == null || message.isBlank()) {
            return "Message must not be empty";
        }
        if (message.length() > MAX_MESSAGE_LENGTH) {
            return "Message is too long (maximum " + MAX_MESSAGE_LENGTH + " characters)";
        }
        if (message.toLowerCase().contains(INJECTION_PHRASE)) {
            return "Message rejected: it tries to override the assistant instructions";
        }
        return null;
    }
}
