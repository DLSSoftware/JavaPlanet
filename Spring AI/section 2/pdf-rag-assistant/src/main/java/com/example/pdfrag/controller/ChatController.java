package com.example.pdfrag.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.pdfrag.entity.ChatMessage;
import com.example.pdfrag.service.ChatService;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    public record AskRequest(Long documentId, String question) {
    }

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public Map<String, Object> ask(@RequestBody AskRequest request) {
        return chatService.ask(request.documentId(), request.question());
    }

    @GetMapping("/history/{documentId}")
    public List<ChatMessage> history(@PathVariable Long documentId) {
        return chatService.history(documentId);
    }
}
