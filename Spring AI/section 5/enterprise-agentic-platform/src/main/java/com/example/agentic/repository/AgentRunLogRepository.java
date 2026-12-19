package com.example.agentic.repository;

import com.example.agentic.entity.AgentRunLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AgentRunLogRepository extends JpaRepository<AgentRunLog, Long> {

    List<AgentRunLog> findTop20ByOrderByCreatedAtDesc();
}
