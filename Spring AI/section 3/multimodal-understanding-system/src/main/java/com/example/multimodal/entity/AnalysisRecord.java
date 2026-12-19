package com.example.multimodal.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** One row for every file the system analyzed (image, document or audio). */
@Entity
@Table(name = "analysis_records")
public class AnalysisRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String inputType;      // IMAGE, DOCUMENT or AUDIO
    private String fileName;
    private String contentType;
    private long fileSize;

    @Column(columnDefinition = "TEXT")
    private String question;

    // text read from the PDF/TXT, or the transcript of the audio (used for follow-up questions)
    @Column(columnDefinition = "LONGTEXT")
    private String extractedText;

    @Column(columnDefinition = "LONGTEXT")
    private String result;

    private LocalDateTime createdAt;

    public AnalysisRecord() {
    }

    public AnalysisRecord(String inputType, String fileName, String contentType, long fileSize, String question) {
        this.inputType = inputType;
        this.fileName = fileName;
        this.contentType = contentType;
        this.fileSize = fileSize;
        this.question = question;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getInputType() { return inputType; }
    public void setInputType(String inputType) { this.inputType = inputType; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public String getExtractedText() { return extractedText; }
    public void setExtractedText(String extractedText) { this.extractedText = extractedText; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
