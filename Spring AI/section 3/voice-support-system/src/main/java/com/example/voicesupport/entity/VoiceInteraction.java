package com.example.voicesupport.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** One voice call: what the customer said, what the assistant answered. */
@Entity
@Table(name = "voice_interactions")
public class VoiceInteraction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerId;

    @Column(columnDefinition = "TEXT")
    private String transcript;   // speech to text of the customer's recording

    @Column(columnDefinition = "TEXT")
    private String reply;        // text answer, which is also spoken back

    private LocalDateTime createdAt;

    public VoiceInteraction() {
    }

    public VoiceInteraction(String customerId, String transcript, String reply) {
        this.customerId = customerId;
        this.transcript = transcript;
        this.reply = reply;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getTranscript() { return transcript; }
    public void setTranscript(String transcript) { this.transcript = transcript; }
    public String getReply() { return reply; }
    public void setReply(String reply) { this.reply = reply; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
