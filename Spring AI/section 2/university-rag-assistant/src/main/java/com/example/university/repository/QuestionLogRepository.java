package com.example.university.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.university.entity.QuestionLog;

public interface QuestionLogRepository extends JpaRepository<QuestionLog, Long> {

    List<QuestionLog> findAllByOrderByAskedAtDesc();
}
