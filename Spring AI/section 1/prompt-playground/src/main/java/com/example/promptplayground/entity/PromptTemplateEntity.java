package com.example.promptplayground.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "prompt_templates")
public class PromptTemplateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    private String description;

    @Column(columnDefinition = "TEXT")
    private String systemText;

    @Column(columnDefinition = "TEXT")
    private String userText;

    public PromptTemplateEntity() {
    }

    public PromptTemplateEntity(Long id, String name, String description, String systemText, String userText) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.systemText = systemText;
        this.userText = userText;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getSystemText() { return systemText; }
    public void setSystemText(String systemText) { this.systemText = systemText; }
    public String getUserText() { return userText; }
    public void setUserText(String userText) { this.userText = userText; }
}
