package com.example.multimodelchat.repository;

import com.example.multimodelchat.entity.ChatLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatLogRepository extends JpaRepository<ChatLog, Long> {

    List<ChatLog> findAllByOrderByIdDesc();

    List<ChatLog> findByProviderOrderByIdDesc(String provider);
}
