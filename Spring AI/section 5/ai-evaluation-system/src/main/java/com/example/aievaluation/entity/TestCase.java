package com.example.aievaluation.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "test_cases")
public class TestCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    /** LLM, RAG or AGENT. */
    @Column(nullable = false, length = 10)
    private String type;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String question;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String expectedAnswer;

    /** Comma separated words that must appear in the answer, for example "Maven,Gradle". */
    @Column(length = 300)
    private String expectedKeywords;

    /** RAG tests: title of the document that must be retrieved. */
    @Column(length = 150)
    private String expectedSource;

    /** AGENT tests: name of the tool that must be called. */
    @Column(length = 100)
    private String expectedTool;

    public TestCase() {
    }

    public TestCase(String name, String type, String question, String expectedAnswer,
                    String expectedKeywords, String expectedSource, String expectedTool) {
        this.name = name;
        this.type = type;
        this.question = question;
        this.expectedAnswer = expectedAnswer;
        this.expectedKeywords = expectedKeywords;
        this.expectedSource = expectedSource;
        this.expectedTool = expectedTool;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getExpectedAnswer() {
        return expectedAnswer;
    }

    public void setExpectedAnswer(String expectedAnswer) {
        this.expectedAnswer = expectedAnswer;
    }

    public String getExpectedKeywords() {
        return expectedKeywords;
    }

    public void setExpectedKeywords(String expectedKeywords) {
        this.expectedKeywords = expectedKeywords;
    }

    public String getExpectedSource() {
        return expectedSource;
    }

    public void setExpectedSource(String expectedSource) {
        this.expectedSource = expectedSource;
    }

    public String getExpectedTool() {
        return expectedTool;
    }

    public void setExpectedTool(String expectedTool) {
        this.expectedTool = expectedTool;
    }
}
