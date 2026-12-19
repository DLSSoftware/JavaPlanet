package com.example.ldapdirectory.repository;

import com.example.ldapdirectory.entity.AccessLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccessLogRepository extends JpaRepository<AccessLog, Long> {
    List<AccessLog> findAllByOrderByAccessedAtDesc();
}
