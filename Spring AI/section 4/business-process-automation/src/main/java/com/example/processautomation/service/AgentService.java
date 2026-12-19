package com.example.processautomation.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * One AI "agent" call: a role (system prompt) plus the text to work on.
 * Every workflow step is built from this single method.
 */
@Service
public class AgentService {

    private final ChatClient chatClient;

    public AgentService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public String ask(String systemPrompt, String userText) {
        return chatClient.prompt()
                .system(systemPrompt)
                // passed as a parameter so braces inside the user's text cannot break the template
                .user(user -> user.text("{input}").param("input", userText))
                .call()
                .content();
    }
}
