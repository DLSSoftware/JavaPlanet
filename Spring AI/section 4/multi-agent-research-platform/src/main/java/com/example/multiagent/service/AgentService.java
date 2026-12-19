package com.example.multiagent.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * Runs one agent: loads the agent's system prompt from the registry and calls the model.
 * An agent can optionally be given a tool object whose @Tool methods it may call.
 */
@Service
public class AgentService {

    private final ChatClient chatClient;
    private final AgentRegistryService registryService;

    public AgentService(ChatClient.Builder chatClientBuilder, AgentRegistryService registryService) {
        this.chatClient = chatClientBuilder.build();
        this.registryService = registryService;
    }

    public String ask(String agentName, String userText) {
        return request(agentName, userText).call().content();
    }

    public String askWithTools(String agentName, String userText, Object toolObject) {
        return request(agentName, userText).tools(toolObject).call().content();
    }

    private ChatClient.ChatClientRequestSpec request(String agentName, String userText) {
        String systemPrompt = registryService.getPrompt(agentName);
        // values are passed as parameters so braces in prompts or text cannot break the template
        return chatClient.prompt()
                .system(system -> system.text("{role}").param("role", systemPrompt))
                .user(user -> user.text("{input}").param("input", userText));
    }
}
