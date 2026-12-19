package com.example.oauth2demo.entity;

import jakarta.persistence.*;
import lombok.Data;

/** Client - the third-party application registered with the Authorization Server. */
@Data
@Entity
@Table(name = "oauth_clients")
public class OAuthClient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "client_id", unique = true, nullable = false)
    private String clientId;

    @Column(name = "client_secret", nullable = false)
    private String clientSecret;

    private String name;

    @Column(name = "redirect_uri", nullable = false)
    private String redirectUri;

    /** Scopes this client is allowed to request, e.g. "profile photos". */
    private String scopes;
}
