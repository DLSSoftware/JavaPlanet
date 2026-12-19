package com.example.oauth2demo.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/** Token the client presents to the Resource Server instead of the user's password. */
@Data
@Entity
@Table(name = "access_tokens")
public class AccessToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 100)
    private String token;

    @Column(name = "client_id")
    private String clientId;

    private String username;

    private String scope;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;
}
