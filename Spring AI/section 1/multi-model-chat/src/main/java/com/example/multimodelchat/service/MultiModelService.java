package com.example.multimodelchat.service;

import com.example.multimodelchat.entity.ChatLog;
import com.example.multimodelchat.repository.ChatLogRepository;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class MultiModelService {

    private static final String SYSTEM_PROMPT =
            "You are a helpful assistant. Answer clearly and keep the answer short.";

    // provider name -> ChatClient
    private final Map<String, ChatClient> clients = new LinkedHashMap<>();
    private final ChatLogRepository chatLogRepository;

    public MultiModelService(OpenAiChatModel openAiChatModel,
                             AnthropicChatModel anthropicChatModel,
                             OllamaChatModel ollamaChatModel,
                             ChatLogRepository chatLogRepository,
                             @Value("${app.gemini.api-key}") String geminiApiKey,
                             @Value("${app.gemini.base-url}") String geminiBaseUrl,
                             @Value("${app.gemini.model}") String geminiModel) {

        this.chatLogRepository = chatLogRepository;

        // OpenAI, Claude and Ollama models are auto-configured by their Spring AI starters
        clients.put("openai", ChatClient.builder(openAiChatModel).defaultSystem(SYSTEM_PROMPT).build());
        clients.put("claude", ChatClient.builder(anthropicChatModel).defaultSystem(SYSTEM_PROMPT).build());
        clients.put("ollama", ChatClient.builder(ollamaChatModel).defaultSystem(SYSTEM_PROMPT).build());

        // Gemini is reached through its OpenAI-compatible endpoint, so we create a second OpenAI-style model
        OpenAiApi geminiApi = OpenAiApi.builder()
                .baseUrl(geminiBaseUrl)
                .apiKey(geminiApiKey)
                .completionsPath("/chat/completions")
                .build();
        OpenAiChatModel geminiChatModel = OpenAiChatModel.builder()
                .openAiApi(geminiApi)
                .defaultOptions(OpenAiChatOptions.builder().model(geminiModel).build())
                .build();
        clients.put("gemini", ChatClient.builder(geminiChatModel).defaultSystem(SYSTEM_PROMPT).build());
    }

    public List<String> getProviders() {
        return new ArrayList<>(clients.keySet());
    }

    // Ask one provider, measure the time and save the result in MySQL
    public Map<String, Object> ask(String provider, String message) {
        String key = provider.toLowerCase();
        ChatClient client = clients.get(key);
        if (client == null) {
            throw new IllegalArgumentException("Unknown provider '" + provider + "'. Use one of " + clients.keySet());
        }

        ChatLog log = new ChatLog();
        log.setProvider(key);
        log.setPrompt(message);

        long start = System.currentTimeMillis();
        try {
            String reply = client.prompt().user(message).call().content();
            log.setResponse(reply);
            log.setStatus("SUCCESS");
        } catch (Exception e) {
            log.setResponse(e.getClass().getSimpleName() + ": " + e.getMessage());
            log.setStatus("FAILED");
        }
        log.setResponseTimeMs(System.currentTimeMillis() - start);
        chatLogRepository.save(log);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("provider", key);
        result.put("status", log.getStatus());
        result.put("responseTimeMs", log.getResponseTimeMs());
        result.put("response", log.getResponse());
        return result;
    }

    // Ask every provider the same question and compare the answers
    public Map<String, Object> compare(String message) {
        Map<String, Object> all = new LinkedHashMap<>();
        for (String provider : clients.keySet()) {
            all.put(provider, ask(provider, message));
        }
        return all;
    }

    public List<ChatLog> getLogs() {
        return chatLogRepository.findAllByOrderByIdDesc();
    }

    public List<ChatLog> getLogsByProvider(String provider) {
        return chatLogRepository.findByProviderOrderByIdDesc(provider.toLowerCase());
    }
}
