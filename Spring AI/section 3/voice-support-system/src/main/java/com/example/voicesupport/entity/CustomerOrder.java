package com.example.voicesupport.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "customer_orders")
public class CustomerOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String orderNumber;

    private String customerId;
    private String itemName;
    private String status;            // PROCESSING, SHIPPED, DELIVERED, CANCELLED
    private LocalDate expectedDelivery;

    @Column(precision = 12, scale = 2)
    private BigDecimal amount;

    public CustomerOrder() {
    }

    public CustomerOrder(String orderNumber, String customerId, String itemName, String status,
                         LocalDate expectedDelivery, BigDecimal amount) {
        this.orderNumber = orderNumber;
        this.customerId = customerId;
        this.itemName = itemName;
        this.status = status;
        this.expectedDelivery = expectedDelivery;
        this.amount = amount;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getExpectedDelivery() { return expectedDelivery; }
    public void setExpectedDelivery(LocalDate expectedDelivery) { this.expectedDelivery = expectedDelivery; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
