package com.example.aievaluation.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "test_results")
public class TestResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long runId;

    private Long testCaseId;

    @Column(length = 150)
    private String testName;

    @Column(length = 10)
    private String type;

    @Column(columnDefinition = "TEXT")
    private String actualAnswer;

    /** Deterministic score: percentage of expected keywords found in the answer. */
    private int keywordScore;

    /** AI judge score (0-100): how close the answer is to the expected answer. */
    private int correctnessScore;

    /** AI judge score (0-100): how well the answer is supported by the retrieved context. */
    private int faithfulnessScore;

    /** RAG only: was the expected document retrieved. */
    private Boolean retrievalHit;

    /** AGENT only: was the expected tool called. */
    private Boolean toolHit;

    private boolean passed;

    private long latencyMs;

    @Column(columnDefinition = "TEXT")
    private String reason;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRunId() {
        return runId;
    }

    public void setRunId(Long runId) {
        this.runId = runId;
    }

    public Long getTestCaseId() {
        return testCaseId;
    }

    public void setTestCaseId(Long testCaseId) {
        this.testCaseId = testCaseId;
    }

    public String getTestName() {
        return testName;
    }

    public void setTestName(String testName) {
        this.testName = testName;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getActualAnswer() {
        return actualAnswer;
    }

    public void setActualAnswer(String actualAnswer) {
        this.actualAnswer = actualAnswer;
    }

    public int getKeywordScore() {
        return keywordScore;
    }

    public void setKeywordScore(int keywordScore) {
        this.keywordScore = keywordScore;
    }

    public int getCorrectnessScore() {
        return correctnessScore;
    }

    public void setCorrectnessScore(int correctnessScore) {
        this.correctnessScore = correctnessScore;
    }

    public int getFaithfulnessScore() {
        return faithfulnessScore;
    }

    public void setFaithfulnessScore(int faithfulnessScore) {
        this.faithfulnessScore = faithfulnessScore;
    }

    public Boolean getRetrievalHit() {
        return retrievalHit;
    }

    public void setRetrievalHit(Boolean retrievalHit) {
        this.retrievalHit = retrievalHit;
    }

    public Boolean getToolHit() {
        return toolHit;
    }

    public void setToolHit(Boolean toolHit) {
        this.toolHit = toolHit;
    }

    public boolean isPassed() {
        return passed;
    }

    public void setPassed(boolean passed) {
        this.passed = passed;
    }

    public long getLatencyMs() {
        return latencyMs;
    }

    public void setLatencyMs(long latencyMs) {
        this.latencyMs = latencyMs;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
