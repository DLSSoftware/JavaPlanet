package com.example.ssoserver.service;

import com.example.ssoserver.entity.UniversityUser;
import com.example.ssoserver.repository.UniversityUserRepository;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Adds the university details (name, email, department, roles) to the OIDC ID token. */
@Service
public class UniversityTokenCustomizer implements OAuth2TokenCustomizer<JwtEncodingContext> {

    private final UniversityUserRepository userRepository;

    public UniversityTokenCustomizer(UniversityUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void customize(JwtEncodingContext context) {
        if (!"id_token".equals(context.getTokenType().getValue())) {
            return;   // only the ID token is customized
        }
        Optional<UniversityUser> found = userRepository.findByUsername(context.getPrincipal().getName());
        if (found.isEmpty()) {
            return;
        }
        UniversityUser user = found.get();
        context.getClaims().claim("name", user.getFullName());
        context.getClaims().claim("preferred_username", user.getUsername());
        context.getClaims().claim("email", user.getEmail());
        context.getClaims().claim("department", user.getDepartment());
        context.getClaims().claim("roles", List.of(user.getRole()));
    }
}
