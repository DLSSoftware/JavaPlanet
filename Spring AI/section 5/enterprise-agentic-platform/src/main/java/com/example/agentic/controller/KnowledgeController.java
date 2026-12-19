package com.example.agentic.controller;

import com.example.agentic.entity.KnowledgeArticle;
import com.example.agentic.service.KnowledgeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    private final KnowledgeService service;

    public KnowledgeController(KnowledgeService service) {
        this.service = service;
    }

    @PostMapping
    public KnowledgeArticle add(@RequestBody KnowledgeArticle article) {
        return service.add(article);
    }

    @GetMapping
    public List<KnowledgeArticle> list() {
        return service.list();
    }

    @GetMapping("/search")
    public List<KnowledgeArticle> search(@RequestParam String keyword) {
        return service.search(keyword);
    }
}
