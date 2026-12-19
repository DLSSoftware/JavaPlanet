package com.example.multimodelchat.controller;

import com.example.multimodelchat.entity.ChatLog;
import com.example.multimodelchat.service.MultiModelService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final MultiModelService multiModelService;

    public ChatController(MultiModelService multiModelService) {
        this.multiModelService = multiModelService;
    }

    @GetMapping("/providers")
    public List<String> providers() {
        return multiModelService.getProviders();
    }

    // Ask the same question to all four providers
    @PostMapping("/compare")
    public Map<String, Object> compare(@RequestBody Map<String, String> request) {
        return multiModelService.compare(request.get("message"));
    }

    // Ask one provider: openai, claude, gemini or ollama
    @PostMapping("/{provider}")
    public Map<String, Object> chat(@PathVariable String provider,
                                    @RequestBody Map<String, String> request) {
        return multiModelService.ask(provider, request.get("message"));
    }

    @GetMapping("/logs")
    public List<ChatLog> logs() {
        return multiModelService.getLogs();
    }

    @GetMapping("/logs/{provider}")
    public List<ChatLog> logsByProvider(@PathVariable String provider) {
        return multiModelService.getLogsByProvider(provider);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadProvider(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", ex.getMessage()));
    }
}
