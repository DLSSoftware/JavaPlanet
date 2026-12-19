package com.example.keycloakiam.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import com.example.keycloakiam.entity.AppUser;
import com.example.keycloakiam.repository.AppUserRepository;

@Service
public class AppUserService {

    private final AppUserRepository appUserRepository;

    public AppUserService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    // Keycloak owns the identity; MySQL only keeps a local profile copy.
    public AppUser syncFromToken(Jwt jwt) {
        AppUser user = appUserRepository.findByKeycloakId(jwt.getSubject()).orElseGet(AppUser::new);
        user.setKeycloakId(jwt.getSubject());
        user.setUsername(jwt.getClaimAsString("preferred_username"));
        user.setEmail(jwt.getClaimAsString("email"));
        user.setLastLogin(LocalDateTime.now());
        return appUserRepository.save(user);
    }

    public List<AppUser> findAll() {
        return appUserRepository.findAll();
    }
}
