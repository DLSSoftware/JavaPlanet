package com.example.promptplayground.controller;

import com.example.promptplayground.entity.PromptHistory;
import com.example.promptplayground.entity.PromptTemplateEntity;
import com.example.promptplayground.service.PlaygroundService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/playground")
public class PlaygroundController {

    private final PlaygroundService service;

    public PlaygroundController(PlaygroundService service) {
        this.service = service;
    }

    // Request bodies kept as small records so no extra dto package is needed
    public record UserRequest(String userPrompt) {}

    public record SystemUserRequest(String systemPrompt, String userPrompt) {}

    public record TemplateRequest(Map<String, Object> variables) {}

    @PostMapping("/chat/user")
    public Map<String, String> userOnly(@RequestBody UserRequest request) {
        return Map.of("response", service.askUserOnly(request.userPrompt()));
    }

    @PostMapping("/chat/system-user")
    public Map<String, String> systemAndUser(@RequestBody SystemUserRequest request) {
        return Map.of("response", service.askWithSystem(request.systemPrompt(), request.userPrompt()));
    }

    @PostMapping("/chat/template/{name}")
    public Map<String, String> byTemplate(@PathVariable String name, @RequestBody TemplateRequest request) {
        return Map.of("response", service.askWithTemplate(name, request.variables()));
    }

    @PostMapping("/templates")
    public PromptTemplateEntity createTemplate(@RequestBody PromptTemplateEntity template) {
        return service.saveTemplate(template);
    }

    @GetMapping("/templates")
    public List<PromptTemplateEntity> templates() {
        return service.getTemplates();
    }

    @GetMapping("/history")
    public List<PromptHistory> history() {
        return service.getHistory();
    }
}
