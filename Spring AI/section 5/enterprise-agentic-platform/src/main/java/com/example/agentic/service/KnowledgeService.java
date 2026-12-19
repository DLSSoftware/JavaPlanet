package com.example.agentic.service;

import com.example.agentic.entity.KnowledgeArticle;
import com.example.agentic.repository.KnowledgeArticleRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class KnowledgeService {

    private final KnowledgeArticleRepository repository;

    public KnowledgeService(KnowledgeArticleRepository repository) {
        this.repository = repository;
    }

    public KnowledgeArticle add(KnowledgeArticle article) {
        article.setId(null);
        return repository.save(article);
    }

    public List<KnowledgeArticle> list() {
        return repository.findAll();
    }

    // Splits the text into words and returns every article that matches any word
    public List<KnowledgeArticle> search(String keywords) {
        Map<Long, KnowledgeArticle> found = new LinkedHashMap<>();
        if (keywords == null || keywords.isBlank()) {
            return new ArrayList<>();
        }
        for (String word : keywords.trim().split("\\s+")) {
            if (word.length() < 3) {
                continue;
            }
            for (KnowledgeArticle article : repository.search(word)) {
                found.put(article.getId(), article);
            }
        }
        return new ArrayList<>(found.values());
    }
}
