package com.example.travelassistant.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String bookingRef;

    private String customerId;
    private String bookingType;   // FLIGHT or HOTEL
    private String itemRef;       // flight number, or hotel id as text
    private String description;

    @Column(precision = 12, scale = 2)
    private BigDecimal amount;

    private String status;        // CONFIRMED or CANCELLED
    private LocalDateTime createdAt;

    public Booking() {
    }

    public Booking(String bookingRef, String customerId, String bookingType, String itemRef,
                   String description, BigDecimal amount) {
        this.bookingRef = bookingRef;
        this.customerId = customerId;
        this.bookingType = bookingType;
        this.itemRef = itemRef;
        this.description = description;
        this.amount = amount;
        this.status = "CONFIRMED";
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getBookingRef() { return bookingRef; }
    public void setBookingRef(String bookingRef) { this.bookingRef = bookingRef; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getBookingType() { return bookingType; }
    public void setBookingType(String bookingType) { this.bookingType = bookingType; }
    public String getItemRef() { return itemRef; }
    public void setItemRef(String itemRef) { this.itemRef = itemRef; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
