package com.example.aievaluation.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "evaluation_runs")
public class EvaluationRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** ALL, LLM, RAG or AGENT. */
    @Column(nullable = false, length = 10)
    private String scope;

    /** RUNNING, BASELINE, STABLE or REGRESSION. */
    @Column(nullable = false, length = 20)
    private String status;

    private LocalDateTime startedAt;

    private LocalDateTime finishedAt;

    private int totalTests;

    private int passedTests;

    private int failedTests;

    private double passRate;

    /** Pass rate of the previous run with the same scope; null for the first run. */
    private Double previousPassRate;

    private double avgCorrectness;

    private long avgLatencyMs;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }

    public void setFinishedAt(LocalDateTime finishedAt) {
        this.finishedAt = finishedAt;
    }

    public int getTotalTests() {
        return totalTests;
    }

    public void setTotalTests(int totalTests) {
        this.totalTests = totalTests;
    }

    public int getPassedTests() {
        return passedTests;
    }

    public void setPassedTests(int passedTests) {
        this.passedTests = passedTests;
    }

    public int getFailedTests() {
        return failedTests;
    }

    public void setFailedTests(int failedTests) {
        this.failedTests = failedTests;
    }

    public double getPassRate() {
        return passRate;
    }

    public void setPassRate(double passRate) {
        this.passRate = passRate;
    }

    public Double getPreviousPassRate() {
        return previousPassRate;
    }

    public void setPreviousPassRate(Double previousPassRate) {
        this.previousPassRate = previousPassRate;
    }

    public double getAvgCorrectness() {
        return avgCorrectness;
    }

    public void setAvgCorrectness(double avgCorrectness) {
        this.avgCorrectness = avgCorrectness;
    }

    public long getAvgLatencyMs() {
        return avgLatencyMs;
    }

    public void setAvgLatencyMs(long avgLatencyMs) {
        this.avgLatencyMs = avgLatencyMs;
    }
}
