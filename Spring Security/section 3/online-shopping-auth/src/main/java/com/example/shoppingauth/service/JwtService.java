package com.example.shoppingauth.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration-ms}")
    private long expirationMs;

    private SecretKey signingKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    // ---------- TOKEN GENERATION ----------
    public String generateToken(String email, String name, String role) {
        Date now = new Date();
        return Jwts.builder()
                .subject(email)                 // who the token belongs to
                .claim("name", name)            // custom claims
                .claim("role", role)
                .issuedAt(now)                  // iat
                .expiration(new Date(now.getTime() + expirationMs))   // exp
                .signWith(signingKey())         // HS256 signature
                .compact();
    }

    // ---------- TOKEN VALIDATION ----------
    public boolean isValid(String token) {
        try {
            readClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public String extractEmail(String token) {
        return readClaims(token).getSubject();
    }

    // Detailed validation result (used by the /validate endpoint)
    public Map<String, Object> inspect(String token) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            Claims claims = readClaims(token);
            result.put("valid", true);
            result.put("subject", claims.getSubject());
            result.put("name", claims.get("name", String.class));
            result.put("role", claims.get("role", String.class));
            result.put("issuedAt", claims.getIssuedAt().toInstant().toString());
            result.put("expiresAt", claims.getExpiration().toInstant().toString());
            result.put("remainingSeconds",
                    (claims.getExpiration().getTime() - System.currentTimeMillis()) / 1000);
        } catch (ExpiredJwtException e) {
            result.put("valid", false);
            result.put("reason", "Token expired");
        } catch (SignatureException e) {
            result.put("valid", false);
            result.put("reason", "Invalid signature (token was modified)");
        } catch (MalformedJwtException e) {
            result.put("valid", false);
            result.put("reason", "Malformed token");
        } catch (JwtException | IllegalArgumentException e) {
            result.put("valid", false);
            result.put("reason", "Invalid token");
        }
        return result;
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    private Claims readClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
