package com.example.knowledge.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.knowledge.entity.KnowledgeArticle;

public interface KnowledgeArticleRepository extends JpaRepository<KnowledgeArticle, Long> {

    // Keyword search part of the hybrid search (runs in MySQL)
    List<KnowledgeArticle> findByTitleContainingIgnoreCaseOrContentContainingIgnoreCase(String title, String content);
}
