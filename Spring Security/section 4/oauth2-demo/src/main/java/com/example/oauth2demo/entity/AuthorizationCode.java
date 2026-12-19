package com.example.oauth2demo.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/** Short-lived, one-time code issued after the user approves the client. */
@Data
@Entity
@Table(name = "authorization_codes")
public class AuthorizationCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;

    @Column(name = "client_id")
    private String clientId;

    private String username;

    private String scope;

    @Column(name = "redirect_uri")
    private String redirectUri;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    private boolean used;
}
