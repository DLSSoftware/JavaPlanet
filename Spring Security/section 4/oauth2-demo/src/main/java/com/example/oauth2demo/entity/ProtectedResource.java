package com.example.oauth2demo.entity;

import jakarta.persistence.*;
import lombok.Data;

/** Data owned by the user and protected by a scope. */
@Data
@Entity
@Table(name = "protected_resources")
public class ProtectedResource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_username", nullable = false)
    private String ownerUsername;

    /** Scope needed to read this resource, e.g. "profile" or "photos". */
    @Column(nullable = false)
    private String scope;

    private String title;

    @Column(length = 1000)
    private String content;
}
