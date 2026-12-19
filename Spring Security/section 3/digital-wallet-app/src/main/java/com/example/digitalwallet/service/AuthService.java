package com.example.digitalwallet.service;

import com.example.digitalwallet.entity.RefreshToken;
import com.example.digitalwallet.entity.User;
import com.example.digitalwallet.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    public User register(String name, String email, String password) {
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setWalletBalance(BigDecimal.ZERO);

        return userRepository.save(user);
    }

    // Login gives BOTH tokens
    public Map<String, Object> login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        RefreshToken refreshToken = refreshTokenService.create(user);
        return tokenResponse(jwtService.generateAccessToken(user.getEmail()), refreshToken.getToken());
    }

    // Renew the access token without asking for the password again.
    // Refresh token rotation: the old refresh token is revoked and a new one is issued.
    @Transactional
    public Map<String, Object> refresh(String refreshTokenValue) {
        RefreshToken oldToken = refreshTokenService.verify(refreshTokenValue);
        User user = oldToken.getUser();

        refreshTokenService.revoke(oldToken);
        RefreshToken newToken = refreshTokenService.create(user);

        return tokenResponse(jwtService.generateAccessToken(user.getEmail()), newToken.getToken());
    }

    // Logout revokes the refresh token, so it can never renew access again
    public void logout(String refreshTokenValue) {
        RefreshToken refreshToken = refreshTokenService.verify(refreshTokenValue);
        refreshTokenService.revoke(refreshToken);
    }

    private Map<String, Object> tokenResponse(String accessToken, String refreshToken) {
        return Map.of(
                "tokenType", "Bearer",
                "accessToken", accessToken,
                "refreshToken", refreshToken,
                "accessTokenExpiresInMs", jwtService.getAccessExpirationMs());
    }
}
