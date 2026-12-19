package com.example.promptplayground.repository;

import com.example.promptplayground.entity.PromptHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PromptHistoryRepository extends JpaRepository<PromptHistory, Long> {

    List<PromptHistory> findAllByOrderByCreatedAtDesc();
}
