package com.example.oauth2demo.service;

import com.example.oauth2demo.entity.*;
import com.example.oauth2demo.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;

/** Authorization Server logic: registers users/clients, issues codes and tokens. */
@Service
public class AuthorizationService {

    private final AppUserRepository userRepository;
    private final OAuthClientRepository clientRepository;
    private final AuthorizationCodeRepository codeRepository;
    private final AccessTokenRepository tokenRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthorizationService(AppUserRepository userRepository,
                                OAuthClientRepository clientRepository,
                                AuthorizationCodeRepository codeRepository,
                                AccessTokenRepository tokenRepository) {
        this.userRepository = userRepository;
        this.clientRepository = clientRepository;
        this.codeRepository = codeRepository;
        this.tokenRepository = tokenRepository;
    }

    // ---------- helpers ----------
    private String need(Map<String, String> body, String key) {
        String value = body.get(key);
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "missing_field: " + key);
        }
        return value.trim();
    }

    private Set<String> parseScopes(String scopes) {
        return new LinkedHashSet<>(Arrays.asList(scopes.trim().split("[ ,]+")));
    }

    // ---------- 1. Resource Owner registration ----------
    public Map<String, Object> registerUser(Map<String, String> body) {
        String username = need(body, "username");
        if (userRepository.findByUsername(username).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "username_already_exists");
        }
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPassword(encoder.encode(need(body, "password")));
        user.setEmail(body.get("email"));
        AppUser saved = userRepository.save(user);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", saved.getId());
        response.put("username", saved.getUsername());
        response.put("email", saved.getEmail());
        return response;
    }

    // ---------- 2. Client registration ----------
    public Map<String, Object> registerClient(Map<String, String> body) {
        OAuthClient client = new OAuthClient();
        client.setName(need(body, "name"));
        client.setRedirectUri(need(body, "redirectUri"));
        client.setScopes(need(body, "scopes"));
        client.setClientId("client-" + UUID.randomUUID().toString().substring(0, 8));
        client.setClientSecret(UUID.randomUUID().toString());
        OAuthClient saved = clientRepository.save(client);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("clientId", saved.getClientId());
        response.put("clientSecret", saved.getClientSecret());
        response.put("name", saved.getName());
        response.put("redirectUri", saved.getRedirectUri());
        response.put("scopes", saved.getScopes());
        return response;
    }

    // ---------- 3. Authorization endpoint (user login + consent) ----------
    public Map<String, String> authorize(Map<String, String> body) {
        OAuthClient client = clientRepository.findByClientId(need(body, "clientId"))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid_client"));

        if (!client.getRedirectUri().equals(need(body, "redirectUri"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid_redirect_uri");
        }

        String scope = need(body, "scope");
        if (!parseScopes(client.getScopes()).containsAll(parseScopes(scope))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid_scope");
        }

        // The user's password is verified only by the Authorization Server, never by the client
        AppUser user = userRepository.findByUsername(need(body, "username"))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid_user"));
        if (!encoder.matches(need(body, "password"), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid_user");
        }

        // Consent: the user approves or denies what the client is asking for
        if (!"true".equalsIgnoreCase(need(body, "approve"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "access_denied");
        }

        AuthorizationCode code = new AuthorizationCode();
        code.setCode(UUID.randomUUID().toString());
        code.setClientId(client.getClientId());
        code.setUsername(user.getUsername());
        code.setScope(scope);
        code.setRedirectUri(client.getRedirectUri());
        code.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        code.setUsed(false);
        codeRepository.save(code);

        Map<String, String> response = new LinkedHashMap<>();
        response.put("code", code.getCode());
        response.put("redirectUri", client.getRedirectUri());
        if (body.get("state") != null) {
            response.put("state", body.get("state"));
        }
        response.put("message", "Client is redirected to redirectUri?code=" + code.getCode());
        return response;
    }

    // ---------- 4. Token endpoint (code -> access token) ----------
    public Map<String, Object> issueToken(Map<String, String> body) {
        if (!"authorization_code".equals(need(body, "grant_type"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "unsupported_grant_type");
        }

        OAuthClient client = clientRepository.findByClientId(need(body, "clientId"))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid_client"));
        if (!client.getClientSecret().equals(need(body, "clientSecret"))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid_client");
        }

        AuthorizationCode code = codeRepository.findByCode(need(body, "code"))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid_grant"));
        if (code.isUsed()
                || code.getExpiresAt().isBefore(LocalDateTime.now())
                || !code.getClientId().equals(client.getClientId())
                || !code.getRedirectUri().equals(need(body, "redirectUri"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid_grant");
        }

        code.setUsed(true);               // an authorization code works only once
        codeRepository.save(code);

        AccessToken token = new AccessToken();
        token.setToken(UUID.randomUUID().toString());
        token.setClientId(client.getClientId());
        token.setUsername(code.getUsername());
        token.setScope(code.getScope());
        token.setExpiresAt(LocalDateTime.now().plusHours(1));
        tokenRepository.save(token);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("access_token", token.getToken());
        response.put("token_type", "Bearer");
        response.put("expires_in", 3600);
        response.put("scope", token.getScope());
        return response;
    }
}
