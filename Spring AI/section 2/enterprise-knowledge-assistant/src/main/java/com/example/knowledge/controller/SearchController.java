package com.example.knowledge.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.knowledge.entity.SearchLog;
import com.example.knowledge.service.KnowledgeAssistantService;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    // hybrid, transform and rerank are optional switches (default: true)
    public record AskRequest(String question, String department,
                             Boolean hybrid, Boolean transform, Boolean rerank) {
    }

    private final KnowledgeAssistantService assistantService;

    public SearchController(KnowledgeAssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @PostMapping("/ask")
    public Map<String, Object> ask(@RequestBody AskRequest request) {
        return assistantService.ask(request.question(), request.department(),
                flag(request.hybrid()), flag(request.transform()), flag(request.rerank()));
    }

    @GetMapping("/logs")
    public List<SearchLog> logs() {
        return assistantService.logs();
    }

    private boolean flag(Boolean value) {
        return value == null || value;
    }
}
