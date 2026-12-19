package com.example.streamingchat.service;

import com.example.streamingchat.entity.ChatMessage;
import com.example.streamingchat.entity.ChatSession;
import com.example.streamingchat.repository.ChatMessageRepository;
import com.example.streamingchat.repository.ChatSessionRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChatService {

    private static final String SYSTEM_PROMPT =
            "You are a helpful assistant in a real-time chat application. Keep answers clear and friendly.";

    private final ChatClient chatClient;
    private final ChatSessionRepository sessionRepository;
    private final ChatMessageRepository messageRepository;

    public ChatService(ChatClient.Builder builder,
                       ChatSessionRepository sessionRepository,
                       ChatMessageRepository messageRepository) {
        this.chatClient = builder.defaultSystem(SYSTEM_PROMPT).build();
        this.sessionRepository = sessionRepository;
        this.messageRepository = messageRepository;
    }

    public ChatSession createSession(String title) {
        return sessionRepository.save(new ChatSession(title));
    }

    public List<ChatSession> getSessions() {
        return sessionRepository.findAll();
    }

    public List<ChatMessage> getMessages(Long sessionId) {
        return messageRepository.findBySessionIdOrderByIdAsc(sessionId);
    }

    // Normal (blocking) call: waits for the complete answer
    public String ask(Long sessionId, String userText) {
        List<Message> prompt = buildPrompt(sessionId, userText);
        messageRepository.save(new ChatMessage(sessionId, "USER", userText));

        String answer = chatClient.prompt().messages(prompt).call().content();

        messageRepository.save(new ChatMessage(sessionId, "ASSISTANT", answer));
        return answer;
    }

    // Streaming call: returns tokens as they are generated
    public Flux<String> stream(Long sessionId, String userText) {
        List<Message> prompt = buildPrompt(sessionId, userText);
        messageRepository.save(new ChatMessage(sessionId, "USER", userText));

        StringBuilder fullAnswer = new StringBuilder();

        return chatClient.prompt()
                .messages(prompt)
                .stream()
                .content()
                .doOnNext(fullAnswer::append)
                .doOnComplete(() ->
                        messageRepository.save(new ChatMessage(sessionId, "ASSISTANT", fullAnswer.toString())));
    }

    // Past messages + the new user message, so the AI remembers the conversation.
    // Messages are passed as objects (not .user(text)) so { } in user text is never treated as a template.
    private List<Message> buildPrompt(Long sessionId, String userText) {
        sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found: " + sessionId));

        List<Message> messages = new ArrayList<>();
        for (ChatMessage saved : messageRepository.findBySessionIdOrderByIdAsc(sessionId)) {
            if ("USER".equals(saved.getRole())) {
                messages.add(new UserMessage(saved.getContent()));
            } else {
                messages.add(new AssistantMessage(saved.getContent()));
            }
        }
        messages.add(new UserMessage(userText));
        return messages;
    }
}
