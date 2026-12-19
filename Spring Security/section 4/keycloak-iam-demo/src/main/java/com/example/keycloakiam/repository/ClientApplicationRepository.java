package com.example.keycloakiam.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.keycloakiam.entity.ClientApplication;

public interface ClientApplicationRepository extends JpaRepository<ClientApplication, Long> {

    boolean existsByClientId(String clientId);
}
