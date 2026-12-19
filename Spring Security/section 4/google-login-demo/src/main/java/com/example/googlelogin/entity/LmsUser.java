package com.example.googlelogin.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/** A student or faculty member who signed in with Google. No password is stored. */
@Data
@Entity
@Table(name = "lms_users")
public class LmsUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Google's unique, permanent user id (the "sub" claim). */
    @Column(name = "google_id", unique = true, nullable = false)
    private String googleId;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(name = "picture_url", length = 500)
    private String pictureUrl;

    /** STUDENT or FACULTY. */
    private String role;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;
}
