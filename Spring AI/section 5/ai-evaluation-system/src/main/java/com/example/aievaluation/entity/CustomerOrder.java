package com.example.aievaluation.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customer_orders")
public class CustomerOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String orderId;

    /** PLACED, SHIPPED or DELIVERED. */
    @Column(nullable = false, length = 20)
    private String status;

    private Double amount;

    /** Number of days since delivery; null while the order is not delivered. */
    private Integer deliveredDaysAgo;

    public CustomerOrder() {
    }

    public CustomerOrder(String orderId, String status, Double amount, Integer deliveredDaysAgo) {
        this.orderId = orderId;
        this.status = status;
        this.amount = amount;
        this.deliveredDaysAgo = deliveredDaysAgo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public Integer getDeliveredDaysAgo() {
        return deliveredDaysAgo;
    }

    public void setDeliveredDaysAgo(Integer deliveredDaysAgo) {
        this.deliveredDaysAgo = deliveredDaysAgo;
    }
}
