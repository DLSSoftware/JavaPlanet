package com.example.aievaluation.service;

import com.example.aievaluation.entity.KnowledgeDocument;
import com.example.aievaluation.repository.KnowledgeDocumentRepository;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DocumentService {

    private static final Set<String> STOP_WORDS = Set.of(
            "what", "does", "have", "this", "that", "with", "from", "your", "about", "much", "many",
            "which", "when", "where", "tell", "please", "there", "their", "will", "are", "the");

    private final KnowledgeDocumentRepository documentRepository;

    public DocumentService(KnowledgeDocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    public List<KnowledgeDocument> findAll() {
        return documentRepository.findAll();
    }

    public KnowledgeDocument create(KnowledgeDocument document) {
        if (document.getTitle() == null || document.getTitle().isBlank()
                || document.getContent() == null || document.getContent().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "title and content are required");
        }
        document.setId(null);
        return documentRepository.save(document);
    }

    public void delete(Long id) {
        if (!documentRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found: " + id);
        }
        documentRepository.deleteById(id);
    }

    /** Simple keyword retrieval: documents that share a meaningful word with the question. */
    public List<KnowledgeDocument> findRelevant(String question) {
        Set<String> words = Arrays.stream(question.toLowerCase().split("\\W+"))
                .filter(w -> w.length() > 3 && !STOP_WORDS.contains(w))
                .collect(Collectors.toSet());
        return documentRepository.findAll().stream()
                .filter(d -> {
                    String text = (d.getTitle() + " " + d.getContent()).toLowerCase();
                    return words.stream().anyMatch(text::contains);
                })
                .collect(Collectors.toList());
    }
}
