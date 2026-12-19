package com.example.chat.service;

import com.example.chat.dto.ChatRequest;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private final String systemPrompt;
    private final int maxHistory;

    public ChatService(ChatClient.Builder builder,
                       @Value("${app.chat.system-prompt}") String systemPrompt,
                       @Value("${app.chat.max-history}") int maxHistory) {
        this.chatClient = builder.build();
        this.systemPrompt = systemPrompt;
        this.maxHistory = maxHistory;
    }

    public Flux<ServerSentEvent<Map<String, String>>> stream(ChatRequest request) {
        if (request == null || request.messages() == null || request.messages().isEmpty()) {
            throw new IllegalArgumentException("messages must not be empty");
        }

        // keep only the latest messages so the prompt stays small
        List<ChatRequest.Msg> history = request.messages();
        if (history.size() > maxHistory) {
            history = history.subList(history.size() - maxHistory, history.size());
        }

        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(systemPrompt));
        for (ChatRequest.Msg m : history) {
            if (m.content() == null || m.content().isBlank()) {
                continue;
            }
            if ("assistant".equalsIgnoreCase(m.role())) {
                messages.add(new AssistantMessage(m.content()));
            } else {
                messages.add(new UserMessage(m.content()));
            }
        }

        // one SSE event per token chunk
        Flux<ServerSentEvent<Map<String, String>>> tokens = chatClient.prompt()
                .messages(messages)
                .stream()
                .content()
                .map(chunk -> ServerSentEvent.<Map<String, String>>builder(Map.of("t", chunk))
                        .event("token")
                        .build());

        ServerSentEvent<Map<String, String>> done = ServerSentEvent.<Map<String, String>>builder(Map.of("done", "true"))
                .event("done")
                .build();

        return tokens
                .concatWith(Flux.just(done))
                .onErrorResume(e -> Flux.just(ServerSentEvent.<Map<String, String>>builder(
                                Map.of("message", String.valueOf(e.getMessage())))
                        .event("error")
                        .build()));
    }
}
