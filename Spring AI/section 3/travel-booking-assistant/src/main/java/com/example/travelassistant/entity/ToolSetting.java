package com.example.travelassistant.entity;

import jakarta.persistence.*;

/**
 * One row per tool. The description and the enabled flag are read from MySQL on every
 * chat request, so tools can be switched on/off or re-described without restarting.
 */
@Entity
@Table(name = "tool_settings")
public class ToolSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String toolName;

    @Column(length = 1000)
    private String description;

    private boolean enabled;

    public ToolSetting() {
    }

    public ToolSetting(String toolName, String description, boolean enabled) {
        this.toolName = toolName;
        this.description = description;
        this.enabled = enabled;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getToolName() { return toolName; }
    public void setToolName(String toolName) { this.toolName = toolName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}
