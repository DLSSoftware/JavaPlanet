package com.example.aievaluation.controller;

import com.example.aievaluation.entity.KnowledgeDocument;
import com.example.aievaluation.service.DocumentService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping
    public List<KnowledgeDocument> list() {
        return documentService.findAll();
    }

    @PostMapping
    public ResponseEntity<KnowledgeDocument> create(@RequestBody KnowledgeDocument document) {
        return ResponseEntity.status(HttpStatus.CREATED).body(documentService.create(document));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        documentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
