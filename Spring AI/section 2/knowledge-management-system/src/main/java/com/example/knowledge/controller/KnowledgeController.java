package com.example.knowledge.controller;

import com.example.knowledge.entity.KnowledgeArticle;
import com.example.knowledge.service.KnowledgeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    private final KnowledgeService service;

    public KnowledgeController(KnowledgeService service) {
        this.service = service;
    }

    // Save an article in MySQL and index its embedding in the chosen vector store
    @PostMapping("/articles")
    public ResponseEntity<KnowledgeArticle> create(@RequestBody KnowledgeArticle article,
                                                   @RequestParam(defaultValue = "pgvector") String store) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saveAndIndex(article, store));
    }

    // Index an existing article in another vector store
    @PostMapping("/articles/{id}/index")
    public KnowledgeArticle index(@PathVariable Long id,
                                  @RequestParam(defaultValue = "pgvector") String store) {
        return service.index(id, store);
    }

    @GetMapping("/articles")
    public List<KnowledgeArticle> all() {
        return service.findAll();
    }

    // Semantic search in the chosen vector store
    @GetMapping("/search")
    public List<Map<String, Object>> search(@RequestParam(defaultValue = "pgvector") String store,
                                            @RequestParam String query,
                                            @RequestParam(defaultValue = "3") int topK) {
        return service.search(store, query, topK);
    }

    @DeleteMapping("/articles/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
