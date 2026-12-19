package com.example.responsibleai.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "validation_reports")
public class ValidationReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String question;

    @Column(columnDefinition = "TEXT")
    private String rawAnswer;

    @Column(columnDefinition = "TEXT")
    private String finalAnswer;

    /** APPROVED, BLOCKED_INPUT, BLOCKED_TOXICITY, BLOCKED_BIAS or BLOCKED_HALLUCINATION. */
    @Column(nullable = false, length = 30)
    private String status;

    /** 0 to 100 score from the AI judge; null when the question was blocked before generation. */
    private Integer groundednessScore;

    private boolean toxic;

    private boolean biased;

    private boolean piiMasked;

    @Column(columnDefinition = "TEXT")
    private String violations;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getRawAnswer() {
        return rawAnswer;
    }

    public void setRawAnswer(String rawAnswer) {
        this.rawAnswer = rawAnswer;
    }

    public String getFinalAnswer() {
        return finalAnswer;
    }

    public void setFinalAnswer(String finalAnswer) {
        this.finalAnswer = finalAnswer;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getGroundednessScore() {
        return groundednessScore;
    }

    public void setGroundednessScore(Integer groundednessScore) {
        this.groundednessScore = groundednessScore;
    }

    public boolean isToxic() {
        return toxic;
    }

    public void setToxic(boolean toxic) {
        this.toxic = toxic;
    }

    public boolean isBiased() {
        return biased;
    }

    public void setBiased(boolean biased) {
        this.biased = biased;
    }

    public boolean isPiiMasked() {
        return piiMasked;
    }

    public void setPiiMasked(boolean piiMasked) {
        this.piiMasked = piiMasked;
    }

    public String getViolations() {
        return violations;
    }

    public void setViolations(String violations) {
        this.violations = violations;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
