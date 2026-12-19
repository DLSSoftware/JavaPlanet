package com.example.pdfrag.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.pdfrag.entity.ChatMessage;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findByDocumentIdOrderByAskedAtAsc(Long documentId);
}
