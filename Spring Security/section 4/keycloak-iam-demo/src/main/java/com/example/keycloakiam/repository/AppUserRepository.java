package com.example.keycloakiam.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.keycloakiam.entity.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByKeycloakId(String keycloakId);
}
