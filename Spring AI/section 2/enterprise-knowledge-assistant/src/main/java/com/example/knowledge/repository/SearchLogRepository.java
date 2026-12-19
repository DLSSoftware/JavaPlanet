package com.example.knowledge.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.knowledge.entity.SearchLog;

public interface SearchLogRepository extends JpaRepository<SearchLog, Long> {

    List<SearchLog> findAllByOrderByCreatedAtDesc();
}
