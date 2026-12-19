package com.example.travelassistant.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "hotels")
public class Hotel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String city;

    @Column(precision = 12, scale = 2)
    private BigDecimal pricePerNight;

    private int stars;
    private int roomsAvailable;

    public Hotel() {
    }

    public Hotel(String name, String city, BigDecimal pricePerNight, int stars, int roomsAvailable) {
        this.name = name;
        this.city = city;
        this.pricePerNight = pricePerNight;
        this.stars = stars;
        this.roomsAvailable = roomsAvailable;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public BigDecimal getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(BigDecimal pricePerNight) { this.pricePerNight = pricePerNight; }
    public int getStars() { return stars; }
    public void setStars(int stars) { this.stars = stars; }
    public int getRoomsAvailable() { return roomsAvailable; }
    public void setRoomsAvailable(int roomsAvailable) { this.roomsAvailable = roomsAvailable; }
}
