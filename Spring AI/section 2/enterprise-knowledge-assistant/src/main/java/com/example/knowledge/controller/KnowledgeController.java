package com.example.knowledge.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.knowledge.entity.KnowledgeArticle;
import com.example.knowledge.service.KnowledgeService;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    public KnowledgeController(KnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    @PostMapping
    public KnowledgeArticle add(@RequestBody KnowledgeArticle article) {
        return knowledgeService.add(article);
    }

    @PostMapping("/bulk")
    public List<KnowledgeArticle> addAll(@RequestBody List<KnowledgeArticle> articles) {
        return knowledgeService.addAll(articles);
    }

    @GetMapping
    public List<KnowledgeArticle> list() {
        return knowledgeService.findAll();
    }
}
