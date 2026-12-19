package com.example.hitl.service;

import com.example.hitl.entity.AuditLog;
import com.example.hitl.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditService {

    private final AuditLogRepository repository;

    public AuditService(AuditLogRepository repository) {
        this.repository = repository;
    }

    public void record(String eventType, String actor, String details, Long approvalId) {
        AuditLog entry = new AuditLog();
        entry.setEventType(eventType);
        entry.setActor(actor);
        entry.setDetails(details);
        entry.setApprovalId(approvalId);
        repository.save(entry);
    }

    public List<AuditLog> latest() {
        return repository.findTop50ByOrderByIdDesc();
    }

    public List<AuditLog> forApproval(Long approvalId) {
        return repository.findByApprovalIdOrderByIdAsc(approvalId);
    }
}
