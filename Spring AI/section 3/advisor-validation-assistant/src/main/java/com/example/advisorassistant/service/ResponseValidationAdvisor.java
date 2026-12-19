package com.example.advisorassistant.service;

import com.example.advisorassistant.entity.AdvisorLog;
import com.example.advisorassistant.entity.ValidationRule;
import com.example.advisorassistant.repository.AdvisorLogRepository;
import com.example.advisorassistant.repository.ValidationRuleRepository;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Custom advisor #2 - RESPONSE PROCESSING and CUSTOM VALIDATION.
 * Runs AFTER the model answered. It validates the answer and, if a rule fails,
 * replaces the answer with a safe message.
 */
@Component
public class ResponseValidationAdvisor implements CallAdvisor {

    private static final int MAX_RESPONSE_LENGTH = 1500;
    private static final String FALLBACK = "Sorry, I cannot share that answer. Please rephrase your question.";

    private final AdvisorLogRepository logRepository;
    private final ValidationRuleRepository ruleRepository;

    public ResponseValidationAdvisor(AdvisorLogRepository logRepository, ValidationRuleRepository ruleRepository) {
        this.logRepository = logRepository;
        this.ruleRepository = ruleRepository;
    }

    @Override
    public String getName() {
        return "ResponseValidationAdvisor";
    }

    @Override
    public int getOrder() {
        return 20; // closer to the model than the interceptor
    }

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
        ChatClientResponse response = chain.nextCall(request);   // the model is called here

        String requestId = String.valueOf(request.context().get("requestId"));
        String answer = extractText(response);
        String reason = validate(answer);

        AdvisorLog log = logRepository.findByRequestId(requestId).orElse(new AdvisorLog(requestId, ""));
        log.setRawResponse(answer);

        if (reason == null) {
            log.setValidationStatus("PASSED");
            log.setFinalResponse(answer);
            logRepository.save(log);
            return response;
        }

        log.setValidationStatus("REPLACED");
        log.setValidationReason(reason);
        log.setFinalResponse(FALLBACK);
        logRepository.save(log);

        ChatResponse replaced = new ChatResponse(
                List.of(new Generation(new AssistantMessage(FALLBACK))),
                response.chatResponse().getMetadata());
        return new ChatClientResponse(replaced, response.context());
    }

    private String extractText(ChatClientResponse response) {
        if (response.chatResponse() == null || response.chatResponse().getResult() == null) {
            return null;
        }
        return response.chatResponse().getResult().getOutput().getText();
    }

    private String validate(String answer) {
        if (answer == null || answer.isBlank()) {
            return "Empty response from the model";
        }
        if (answer.length() > MAX_RESPONSE_LENGTH) {
            return "Response is longer than " + MAX_RESPONSE_LENGTH + " characters";
        }
        String lower = answer.toLowerCase();
        for (ValidationRule rule : ruleRepository.findByActiveTrue()) {
            if (lower.contains(rule.getKeyword().toLowerCase())) {
                return "Response contains blocked keyword: " + rule.getKeyword();
            }
        }
        return null;
    }
}
