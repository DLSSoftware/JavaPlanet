package com.example.learningassistant.repository;

import com.example.learningassistant.entity.ChatHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ChatHistoryRepository extends JpaRepository<ChatHistory, Long> {

    // latest 10 messages (the memory window), newest first
    List<ChatHistory> findTop10ByConversationIdOrderByIdDesc(String conversationId);

    // full transcript, oldest first
    List<ChatHistory> findByConversationIdOrderByIdAsc(String conversationId);

    @Transactional
    void deleteByConversationId(String conversationId);
}
