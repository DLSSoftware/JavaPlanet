package com.example.universityapp.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The same code runs as Student Portal, Library App or Faculty Portal.
 * Only the profile file (name, port, client-id, allowed roles) changes.
 */
@RestController
public class AppController {

    @Value("${app.name:University App}")
    private String appName;

    @Value("${app.allowed-roles:STUDENT,FACULTY,ADMIN}")
    private String allowedRoles;

    // Any URL needs login. If the user has no session here, Spring redirects to the SSO server.
    @GetMapping("/")
    public Map<String, Object> home(@AuthenticationPrincipal OidcUser user) {
        List<String> roles = user.getClaimAsStringList("roles");
        List<String> allowed = Arrays.stream(allowedRoles.split(",")).map(String::trim).toList();

        if (roles == null || roles.stream().noneMatch(allowed::contains)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    appName + " is not available for role " + roles);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("application", appName);
        response.put("message", "Single Sign-On successful. Welcome, " + user.getFullName());
        response.put("username", user.getClaimAsString("preferred_username"));
        response.put("email", user.getEmail());
        response.put("department", user.getClaimAsString("department"));
        response.put("roles", roles);
        response.put("issuer", user.getClaimAsString("iss"));
        response.put("subject", user.getSubject());
        return response;
    }

    // The raw claims of the OIDC ID token issued by the SSO server
    @GetMapping("/claims")
    public Map<String, String> claims(@AuthenticationPrincipal OidcUser user) {
        Map<String, String> response = new LinkedHashMap<>();
        user.getIdToken().getClaims().forEach((key, value) -> response.put(key, String.valueOf(value)));
        return response;
    }
}
