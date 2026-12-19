package com.example.streamingchat.controller;

import com.example.streamingchat.entity.ChatMessage;
import com.example.streamingchat.entity.ChatSession;
import com.example.streamingchat.service.ChatService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService service;

    public ChatController(ChatService service) {
        this.service = service;
    }

    // Request bodies kept as small records so no extra dto package is needed
    public record SessionRequest(String title) {}

    public record MessageRequest(String message) {}

    @PostMapping("/sessions")
    public ChatSession createSession(@RequestBody SessionRequest request) {
        return service.createSession(request.title());
    }

    @GetMapping("/sessions")
    public List<ChatSession> sessions() {
        return service.getSessions();
    }

    @GetMapping("/sessions/{id}/messages")
    public List<ChatMessage> messages(@PathVariable Long id) {
        return service.getMessages(id);
    }

    // Normal response: the full answer arrives at once
    @PostMapping("/sessions/{id}/ask")
    public Map<String, String> ask(@PathVariable Long id, @RequestBody MessageRequest request) {
        return Map.of("response", service.ask(id, request.message()));
    }

    // Streaming response: Server-Sent Events, tokens arrive one by one
    @PostMapping(value = "/sessions/{id}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@PathVariable Long id, @RequestBody MessageRequest request) {
        return service.stream(id, request.message());
    }
}
