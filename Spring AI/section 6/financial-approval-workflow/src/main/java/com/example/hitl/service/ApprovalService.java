package com.example.hitl.service;

import com.example.hitl.entity.ApprovalRequest;
import com.example.hitl.entity.AuditLog;
import com.example.hitl.repository.ApprovalRequestRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

// The human side of the workflow: approve or reject a pending tool call
@Service
public class ApprovalService {

    private final ApprovalRequestRepository repository;
    private final FinanceTools financeTools;
    private final AuditService auditService;

    public ApprovalService(ApprovalRequestRepository repository,
                           FinanceTools financeTools,
                           AuditService auditService) {
        this.repository = repository;
        this.financeTools = financeTools;
        this.auditService = auditService;
    }

    public List<ApprovalRequest> list(String status) {
        if (status == null || status.isBlank()) {
            return repository.findAllByOrderByCreatedAtDesc();
        }
        return repository.findByStatusOrderByCreatedAtDesc(status.trim().toUpperCase());
    }

    public ApprovalRequest get(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Approval request " + id + " not found"));
    }

    public ApprovalRequest decide(Long id, String decision, String approver, String role, String comment) {
        ApprovalRequest request = get(id);

        String choice = decision == null ? "" : decision.trim().toUpperCase();
        String approverRole = role == null ? "" : role.trim().toUpperCase();

        if (approver == null || approver.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "approver is required");
        }
        if (!choice.equals("APPROVE") && !choice.equals("REJECT")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "decision must be APPROVE or REJECT");
        }
        if (!approverRole.equals("MANAGER") && !approverRole.equals("DIRECTOR")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "role must be MANAGER or DIRECTOR");
        }
        if (!"PENDING".equals(request.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Request " + id + " is already " + request.getStatus());
        }

        // Rule 1: nobody can approve their own request (separation of duties)
        if (approver.trim().equalsIgnoreCase(request.getRequestedBy())) {
            deny(request, approver, "requester cannot decide their own request");
        }
        // Rule 2: the approver must have a high enough role
        if ("DIRECTOR".equals(request.getRequiredRole()) && !"DIRECTOR".equals(approverRole)) {
            deny(request, approver, "this request needs a DIRECTOR");
        }

        request.setDecidedBy(approver.trim());
        request.setDecisionComment(comment);
        request.setDecidedAt(LocalDateTime.now());

        if (choice.equals("REJECT")) {
            request.setStatus("REJECTED");
            repository.save(request);
            auditService.record("REJECTED", approver, String.valueOf(comment), id);
            return request;
        }

        request.setStatus("APPROVED");
        repository.save(request);
        auditService.record("APPROVED", approver, String.valueOf(comment), id);

        // The tool runs only now, after the human said yes
        String result = financeTools.execute(request.getToolName(), request.getToolArguments());
        request.setExecutionResult(result);
        if (result.startsWith("FAILED")) {
            request.setStatus("FAILED");
            auditService.record("EXECUTION_FAILED", "SYSTEM", result, id);
        } else {
            request.setStatus("EXECUTED");
            auditService.record("EXECUTED", "SYSTEM", result, id);
        }
        return repository.save(request);
    }

    public List<AuditLog> latestAudit() {
        return auditService.latest();
    }

    public List<AuditLog> auditFor(Long id) {
        get(id);
        return auditService.forApproval(id);
    }

    private void deny(ApprovalRequest request, String approver, String reason) {
        auditService.record("DECISION_DENIED", approver, reason, request.getId());
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Decision not allowed: " + reason);
    }
}
