package com.example.personalassistant.controller;

import com.example.personalassistant.entity.ChatMessage;
import com.example.personalassistant.service.AssistantService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assistant")
public class AssistantController {

    private final AssistantService assistantService;

    public AssistantController(AssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @PostMapping("/chat")
    public Map<String, String> chat(@RequestBody Map<String, String> request) {
        String sessionId = request.getOrDefault("sessionId", "default");
        String reply = assistantService.chat(sessionId, request.get("message"));
        return Map.of("sessionId", sessionId, "reply", reply);
    }

    @GetMapping("/history/{sessionId}")
    public List<ChatMessage> history(@PathVariable String sessionId) {
        return assistantService.getHistory(sessionId);
    }

    @GetMapping("/plan")
    public Map<String, String> plan() {
        return Map.of("plan", assistantService.planMyDay());
    }
}
