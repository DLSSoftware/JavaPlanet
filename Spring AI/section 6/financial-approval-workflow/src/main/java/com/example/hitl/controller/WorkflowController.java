package com.example.hitl.controller;

import com.example.hitl.entity.ApprovalRequest;
import com.example.hitl.entity.AuditLog;
import com.example.hitl.service.ApprovalService;
import com.example.hitl.service.FinanceAgentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/workflow")
public class WorkflowController {

    private final FinanceAgentService agentService;
    private final ApprovalService approvalService;

    public WorkflowController(FinanceAgentService agentService, ApprovalService approvalService) {
        this.agentService = agentService;
        this.approvalService = approvalService;
    }

    // Step 1: the user asks the AI to do something
    @PostMapping("/requests")
    public Map<String, Object> submit(@RequestBody Map<String, String> body) {
        return agentService.submit(body.get("request"), body.get("requestedBy"));
    }

    @GetMapping("/approvals")
    public List<ApprovalRequest> approvals(@RequestParam(required = false) String status) {
        return approvalService.list(status);
    }

    @GetMapping("/approvals/{id}")
    public ApprovalRequest approval(@PathVariable Long id) {
        return approvalService.get(id);
    }

    // Step 2: a human approves or rejects
    @PostMapping("/approvals/{id}/decision")
    public ApprovalRequest decide(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return approvalService.decide(id, body.get("decision"), body.get("approver"),
                body.get("role"), body.get("comment"));
    }

    @GetMapping("/approvals/{id}/audit")
    public List<AuditLog> auditForApproval(@PathVariable Long id) {
        return approvalService.auditFor(id);
    }

    @GetMapping("/audit")
    public List<AuditLog> audit() {
        return approvalService.latestAudit();
    }
}
