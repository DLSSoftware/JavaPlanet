package com.example.secureai.controller;

import com.example.secureai.entity.ChatHistory;
import com.example.secureai.service.AssistantService;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assistant")
public class AssistantController {

    private final AssistantService assistantService;

    public AssistantController(AssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @PostMapping("/ask")
    public ChatHistory ask(Authentication authentication, @RequestBody Map<String, String> body) {
        return assistantService.ask(authentication, body.get("question"));
    }

    @GetMapping("/history")
    public List<ChatHistory> history(Authentication authentication) {
        return assistantService.myHistory(authentication);
    }
}
