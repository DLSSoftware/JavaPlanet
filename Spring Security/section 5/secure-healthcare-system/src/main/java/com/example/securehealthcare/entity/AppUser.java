package com.example.securehealthcare.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "app_users")
public class AppUser {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "username is required")
    @Size(min = 3, max = 30, message = "username must be 3 to 30 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_]*$", message = "username may contain only letters, digits and underscore")
    @Column(nullable = false, unique = true)
    private String username;

    // Stored as a BCrypt hash. Accepted in requests, never returned in responses.
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @NotBlank(message = "password is required")
    @Column(nullable = false)
    private String password;

    @NotBlank(message = "role is required")
    @Pattern(regexp = "^(ADMIN|DOCTOR|PATIENT)$", message = "role must be ADMIN, DOCTOR or PATIENT")
    @Column(nullable = false)
    private String role;

    private boolean enabled = true;

    @JsonIgnore
    private int failedAttempts = 0;

    @JsonIgnore
    private LocalDateTime lockUntil;

    public AppUser() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public int getFailedAttempts() { return failedAttempts; }
    public void setFailedAttempts(int failedAttempts) { this.failedAttempts = failedAttempts; }

    public LocalDateTime getLockUntil() { return lockUntil; }
    public void setLockUntil(LocalDateTime lockUntil) { this.lockUntil = lockUntil; }
}
