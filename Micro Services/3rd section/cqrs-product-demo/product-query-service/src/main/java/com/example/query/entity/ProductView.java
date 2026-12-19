package com.example.query.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

// READ MODEL: shaped for queries. The id comes from the command side (no auto-generation),
// and extra query-friendly fields (availability, lastSyncedAt) are added.
@Entity
@Table(name = "product_views")
public class ProductView {

    @Id
    private Long id;

    private String name;
    private String category;
    private Double price;
    private Integer stock;
    private String description;

    // IN_STOCK / LOW_STOCK / OUT_OF_STOCK - pre-computed so queries are simple and fast
    private String availability;

    private LocalDateTime lastSyncedAt;

    public ProductView() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }

    public LocalDateTime getLastSyncedAt() { return lastSyncedAt; }
    public void setLastSyncedAt(LocalDateTime lastSyncedAt) { this.lastSyncedAt = lastSyncedAt; }
}
