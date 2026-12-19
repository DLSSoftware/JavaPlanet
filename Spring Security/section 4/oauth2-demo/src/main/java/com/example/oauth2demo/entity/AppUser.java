package com.example.oauth2demo.entity;

import jakarta.persistence.*;
import lombok.Data;

/** Resource Owner - the person who owns the data. */
@Data
@Entity
@Table(name = "app_users")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;   // stored as BCrypt hash

    private String email;
}
