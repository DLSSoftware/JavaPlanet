package com.example.knowledge.service;

import java.io.File;
import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.knowledge.entity.KnowledgeArticle;
import com.example.knowledge.repository.KnowledgeArticleRepository;

@Service
public class KnowledgeService {

    private final KnowledgeArticleRepository articleRepository;
    private final SimpleVectorStore vectorStore;
    private final String vectorFile;

    public KnowledgeService(KnowledgeArticleRepository articleRepository,
                            SimpleVectorStore vectorStore,
                            @Value("${app.vector-store-file}") String vectorFile) {
        this.articleRepository = articleRepository;
        this.vectorStore = vectorStore;
        this.vectorFile = vectorFile;
    }

    // Save in MySQL (for keyword search) AND in the vector store (for semantic search)
    public KnowledgeArticle add(KnowledgeArticle article) {
        if (article.getDepartment() == null || article.getDepartment().isBlank()) {
            article.setDepartment("General");
        }
        article.setId(null);
        KnowledgeArticle saved = articleRepository.save(article);

        Document document = new Document(
                String.valueOf(saved.getId()),
                saved.getTitle() + ". " + saved.getContent(),
                Map.of("title", saved.getTitle(), "department", saved.getDepartment()));
        vectorStore.add(List.of(document));
        vectorStore.save(new File(vectorFile));
        return saved;
    }

    public List<KnowledgeArticle> addAll(List<KnowledgeArticle> articles) {
        return articles.stream().map(this::add).toList();
    }

    public List<KnowledgeArticle> findAll() {
        return articleRepository.findAll();
    }
}
