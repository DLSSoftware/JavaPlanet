package com.example.secureai.repository;

import com.example.secureai.entity.ChatHistory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatHistoryRepository extends JpaRepository<ChatHistory, Long> {

    List<ChatHistory> findByUsernameOrderByCreatedAtDesc(String username);

    List<ChatHistory> findAllByOrderByCreatedAtDesc();
}
