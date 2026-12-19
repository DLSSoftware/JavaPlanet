package com.example.hitl.repository;

import com.example.hitl.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findTop50ByOrderByIdDesc();

    List<AuditLog> findByApprovalIdOrderByIdAsc(Long approvalId);
}
