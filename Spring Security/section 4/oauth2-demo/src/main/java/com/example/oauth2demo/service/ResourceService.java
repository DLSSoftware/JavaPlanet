package com.example.oauth2demo.service;

import com.example.oauth2demo.entity.AccessToken;
import com.example.oauth2demo.entity.ProtectedResource;
import com.example.oauth2demo.repository.AccessTokenRepository;
import com.example.oauth2demo.repository.AppUserRepository;
import com.example.oauth2demo.repository.ProtectedResourceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;

/** Resource Server logic: validates the access token and returns only the permitted data. */
@Service
public class ResourceService {

    private final ProtectedResourceRepository resourceRepository;
    private final AccessTokenRepository tokenRepository;
    private final AppUserRepository userRepository;

    public ResourceService(ProtectedResourceRepository resourceRepository,
                           AccessTokenRepository tokenRepository,
                           AppUserRepository userRepository) {
        this.resourceRepository = resourceRepository;
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
    }

    // The resource owner stores some data under a scope
    public ProtectedResource addResource(Map<String, String> body) {
        String username = body.get("username");
        if (username == null || userRepository.findByUsername(username).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid_user");
        }
        if (body.get("scope") == null || body.get("scope").isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "missing_field: scope");
        }
        ProtectedResource resource = new ProtectedResource();
        resource.setOwnerUsername(username);
        resource.setScope(body.get("scope").trim());
        resource.setTitle(body.get("title"));
        resource.setContent(body.get("content"));
        return resourceRepository.save(resource);
    }

    // The client calls this with "Authorization: Bearer <access_token>"
    public List<ProtectedResource> getResources(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "missing_bearer_token");
        }
        String tokenValue = authorizationHeader.substring(7).trim();

        AccessToken token = tokenRepository.findByToken(tokenValue)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid_token"));
        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "token_expired");
        }

        Set<String> grantedScopes = new LinkedHashSet<>(Arrays.asList(token.getScope().split("[ ,]+")));
        return resourceRepository.findByOwnerUsernameAndScopeIn(token.getUsername(), grantedScopes);
    }
}
