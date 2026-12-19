package com.example.advisorassistant.entity;

import jakarta.persistence.*;

/** A blocked keyword. If the model's answer contains it, the answer is replaced. */
@Entity
@Table(name = "validation_rules")
public class ValidationRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String keyword;

    private boolean active = true;

    public ValidationRule() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
