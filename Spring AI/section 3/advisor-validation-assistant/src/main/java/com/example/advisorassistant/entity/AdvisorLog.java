package com.example.advisorassistant.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** One row per question. Both custom advisors write into this row. */
@Entity
@Table(name = "advisor_logs")
public class AdvisorLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, length = 36)
    private String requestId;

    @Column(columnDefinition = "TEXT")
    private String userMessage;

    private String inputStatus;        // ALLOWED or BLOCKED (set by RequestInterceptorAdvisor)

    @Column(columnDefinition = "TEXT")
    private String rawResponse;        // what the model really said

    @Column(columnDefinition = "TEXT")
    private String finalResponse;      // what the learner received

    private String validationStatus;   // PASSED or REPLACED (set by ResponseValidationAdvisor)
    private String validationReason;
    private Long latencyMs;
    private LocalDateTime createdAt;

    public AdvisorLog() {
    }

    public AdvisorLog(String requestId, String userMessage) {
        this.requestId = requestId;
        this.userMessage = userMessage;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public String getUserMessage() { return userMessage; }
    public void setUserMessage(String userMessage) { this.userMessage = userMessage; }
    public String getInputStatus() { return inputStatus; }
    public void setInputStatus(String inputStatus) { this.inputStatus = inputStatus; }
    public String getRawResponse() { return rawResponse; }
    public void setRawResponse(String rawResponse) { this.rawResponse = rawResponse; }
    public String getFinalResponse() { return finalResponse; }
    public void setFinalResponse(String finalResponse) { this.finalResponse = finalResponse; }
    public String getValidationStatus() { return validationStatus; }
    public void setValidationStatus(String validationStatus) { this.validationStatus = validationStatus; }
    public String getValidationReason() { return validationReason; }
    public void setValidationReason(String validationReason) { this.validationReason = validationReason; }
    public Long getLatencyMs() { return latencyMs; }
    public void setLatencyMs(Long latencyMs) { this.latencyMs = latencyMs; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
