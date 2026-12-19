package com.example.promptplayground.service;

import com.example.promptplayground.entity.PromptHistory;
import com.example.promptplayground.entity.PromptTemplateEntity;
import com.example.promptplayground.repository.PromptHistoryRepository;
import com.example.promptplayground.repository.PromptTemplateRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PlaygroundService {

    private final ChatClient chatClient;
    private final PromptTemplateRepository templateRepository;
    private final PromptHistoryRepository historyRepository;

    public PlaygroundService(ChatClient.Builder builder,
                             PromptTemplateRepository templateRepository,
                             PromptHistoryRepository historyRepository) {
        this.chatClient = builder.build();
        this.templateRepository = templateRepository;
        this.historyRepository = historyRepository;
    }

    // 1. Plain user prompt only (no system prompt)
    public String askUserOnly(String userPrompt) {
        String answer = chatClient.prompt()
                .user(userPrompt)
                .call()
                .content();
        historyRepository.save(new PromptHistory("USER_ONLY", null, userPrompt, answer));
        return answer;
    }

    // 2. System prompt + user prompt
    public String askWithSystem(String systemPrompt, String userPrompt) {
        String answer = chatClient.prompt()
                .system(systemPrompt)
                .user(userPrompt)
                .call()
                .content();
        historyRepository.save(new PromptHistory("SYSTEM_USER", systemPrompt, userPrompt, answer));
        return answer;
    }

    // 3. Saved template with {placeholders} filled from variables
    public String askWithTemplate(String templateName, Map<String, Object> variables) {
        PromptTemplateEntity template = templateRepository.findByName(templateName)
                .orElseThrow(() -> new IllegalArgumentException("Template not found: " + templateName));

        String answer = chatClient.prompt()
                .system(s -> s.text(template.getSystemText()).params(variables))
                .user(u -> u.text(template.getUserText()).params(variables))
                .call()
                .content();

        historyRepository.save(new PromptHistory("TEMPLATE:" + templateName,
                fill(template.getSystemText(), variables),
                fill(template.getUserText(), variables),
                answer));
        return answer;
    }

    public PromptTemplateEntity saveTemplate(PromptTemplateEntity template) {
        return templateRepository.save(template);
    }

    public List<PromptTemplateEntity> getTemplates() {
        return templateRepository.findAll();
    }

    public List<PromptHistory> getHistory() {
        return historyRepository.findAllByOrderByCreatedAtDesc();
    }

    // Simple placeholder replacement, only used to store a readable copy in history
    private String fill(String text, Map<String, Object> variables) {
        String result = text;
        for (Map.Entry<String, Object> entry : new HashMap<>(variables).entrySet()) {
            result = result.replace("{" + entry.getKey() + "}", String.valueOf(entry.getValue()));
        }
        return result;
    }
}
