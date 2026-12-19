package com.example.keycloakiam.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.keycloakiam.entity.AppUser;
import com.example.keycloakiam.service.AppUserService;

@RestController
@RequestMapping("/api")
public class IamController {

    private final AppUserService appUserService;

    public IamController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    // Public - no token needed
    @GetMapping("/public/info")
    public Map<String, String> info() {
        return Map.of("application", "Centralized IAM Demo", "status", "UP");
    }

    // Any authenticated user - shows what Keycloak put in the token
    @GetMapping("/me")
    public Map<String, Object> me(@AuthenticationPrincipal Jwt jwt, Authentication authentication) {
        AppUser saved = appUserService.syncFromToken(jwt);
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).sorted().toList();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("dbId", saved.getId());
        response.put("keycloakId", jwt.getSubject());
        response.put("username", jwt.getClaimAsString("preferred_username"));
        response.put("email", jwt.getClaimAsString("email"));
        response.put("roles", roles);
        return response;
    }

    // ADMIN only
    @GetMapping("/users")
    public List<AppUser> users() {
        return appUserService.findAll();
    }
}
