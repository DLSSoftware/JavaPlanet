package com.example.orderservice.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// One row for every step (and every compensation) of the saga of an order
@Entity
@Table(name = "saga_log")
public class SagaLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long orderId;

    @Column(nullable = false)
    private String step;

    @Column(nullable = false)
    private String status;

    @Column(length = 500)
    private String message;

    private LocalDateTime createdAt;

    public SagaLog() {
    }

    public SagaLog(Long orderId, String step, String status, String message) {
        this.orderId = orderId;
        this.step = step;
        this.status = status;
        this.message = message;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getStep() { return step; }
    public void setStep(String step) { this.step = step; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
