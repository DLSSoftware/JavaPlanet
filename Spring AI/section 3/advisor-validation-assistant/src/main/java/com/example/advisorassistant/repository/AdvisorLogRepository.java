package com.example.advisorassistant.repository;

import com.example.advisorassistant.entity.AdvisorLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AdvisorLogRepository extends JpaRepository<AdvisorLog, Long> {

    Optional<AdvisorLog> findByRequestId(String requestId);

    List<AdvisorLog> findAllByOrderByIdDesc();
}
