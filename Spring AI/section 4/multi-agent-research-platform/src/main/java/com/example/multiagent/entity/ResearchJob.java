package com.example.multiagent.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

// One report request handled by the team of agents
@Entity
@Table(name = "research_jobs")
public class ResearchJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String topic;

    // RUNNING, COMPLETED or FAILED
    private String status;

    @Column(columnDefinition = "LONGTEXT")
    private String finalReport;

    private int revisionRounds;

    private boolean approvedByReviewer;

    private long durationMs;

    private LocalDateTime createdAt;

    public ResearchJob() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getFinalReport() { return finalReport; }
    public void setFinalReport(String finalReport) { this.finalReport = finalReport; }

    public int getRevisionRounds() { return revisionRounds; }
    public void setRevisionRounds(int revisionRounds) { this.revisionRounds = revisionRounds; }

    public boolean isApprovedByReviewer() { return approvedByReviewer; }
    public void setApprovedByReviewer(boolean approvedByReviewer) { this.approvedByReviewer = approvedByReviewer; }

    public long getDurationMs() { return durationMs; }
    public void setDurationMs(long durationMs) { this.durationMs = durationMs; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
