package com.example.universityauth.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AuthController {

    // Public - no token needed
    @GetMapping("/public/info")
    public Map<String, String> info() {
        return Map.of("application", "University Authentication System",
                      "identityProvider", "Keycloak (OAuth 2.0 + OpenID Connect)");
    }

    // Any logged-in user - shows what Keycloak put inside the access token
    @GetMapping("/me")
    public Map<String, Object> me(@AuthenticationPrincipal Jwt jwt, Authentication authentication) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("username", jwt.getClaimAsString("preferred_username"));
        result.put("email", jwt.getClaimAsString("email"));
        result.put("name", jwt.getClaimAsString("name"));
        result.put("issuer", jwt.getIssuer().toString());
        result.put("roles", authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).toList());
        return result;
    }
}
