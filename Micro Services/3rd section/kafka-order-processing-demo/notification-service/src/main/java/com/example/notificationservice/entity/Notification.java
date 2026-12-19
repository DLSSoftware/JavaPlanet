package com.example.notificationservice.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// type: ORDER_RECEIVED | ORDER_CONFIRMED | ORDER_REJECTED
@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // id of the Kafka event that caused this notification (unique: the same event is never handled twice)
    @Column(nullable = false, unique = true)
    private String eventId;

    @Column(nullable = false)
    private Long orderId;

    private String customerName;

    private String customerEmail;

    private String type;

    @Column(length = 500)
    private String message;

    private LocalDateTime createdAt;

    public Notification() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
