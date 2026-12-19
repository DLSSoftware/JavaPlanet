package com.example.personalassistant.repository;

import com.example.personalassistant.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    // last 10 messages of a conversation (newest first)
    List<ChatMessage> findTop10BySessionIdOrderByIdDesc(String sessionId);

    List<ChatMessage> findBySessionIdOrderByIdAsc(String sessionId);
}
