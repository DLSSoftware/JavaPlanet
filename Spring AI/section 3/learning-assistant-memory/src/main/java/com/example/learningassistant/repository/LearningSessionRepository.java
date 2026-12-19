package com.example.learningassistant.repository;

import com.example.learningassistant.entity.LearningSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LearningSessionRepository extends JpaRepository<LearningSession, String> {

    List<LearningSession> findByLearnerIdOrderByCreatedAtDesc(Long learnerId);
}
