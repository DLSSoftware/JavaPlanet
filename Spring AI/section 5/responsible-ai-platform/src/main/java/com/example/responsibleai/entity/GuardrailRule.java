package com.example.responsibleai.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "guardrail_rules")
public class GuardrailRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** INJECTION, TOXICITY or BIAS. */
    @Column(nullable = false, length = 20)
    private String category;

    @Column(nullable = false, length = 200)
    private String keyword;

    @Column(nullable = false)
    private boolean active = true;

    public GuardrailRule() {
    }

    public GuardrailRule(String category, String keyword, boolean active) {
        this.category = category;
        this.keyword = keyword;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
