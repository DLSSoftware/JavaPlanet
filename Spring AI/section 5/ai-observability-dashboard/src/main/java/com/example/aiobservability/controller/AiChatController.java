package com.example.aiobservability.controller;

import com.example.aiobservability.entity.AiCallLog;
import com.example.aiobservability.service.AiMonitoringService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiChatController {

    private final AiMonitoringService service;

    public AiChatController(AiMonitoringService service) {
        this.service = service;
    }

    @PostMapping("/chat")
    public AiCallLog chat(@RequestBody Map<String, String> body) {
        String prompt = body.get("prompt");
        if (prompt == null || prompt.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "prompt is required");
        }
        return service.chat(prompt);
    }
}
