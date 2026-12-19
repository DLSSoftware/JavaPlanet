package com.example.gateway.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

// GATEWAY AUTHENTICATION: every request passes through this filter before it is routed.
// Valid token  -> the request is forwarded WITH the original Authorization header (token relay).
// Missing/bad  -> the request is rejected here with 401 and never reaches a microservice.
@Component
public class JwtGatewayFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(JwtGatewayFilter.class);

    private final JwtService jwtService;

    public JwtGatewayFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        // Public endpoints: no token needed
        if (path.equals("/auth/login") || path.equals("/auth/register")) {
            return chain.filter(exchange);
        }

        String header = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith("Bearer ")) {
            log.warn("Rejected {} - no bearer token", path);
            return unauthorized(exchange, "Bearer token required");
        }

        try {
            Claims claims = jwtService.parse(header.substring(7));
            String username = claims.getSubject();
            String role = claims.get("role", String.class);
            log.info("Authenticated {} ({}) -> routing {}", username, role, path);

            // Remove any identity headers sent by the client (spoofing protection), then add trusted ones.
            // The Authorization header is NOT touched, so it is relayed to the downstream service.
            ServerHttpRequest request = exchange.getRequest().mutate()
                    .headers(headers -> {
                        headers.remove("X-User-Name");
                        headers.remove("X-User-Role");
                        headers.add("X-User-Name", username);
                        headers.add("X-User-Role", role);
                    })
                    .build();
            return chain.filter(exchange.mutate().request(request).build());

        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Rejected {} - invalid token: {}", path, e.getMessage());
            return unauthorized(exchange, "Invalid or expired token");
        }
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] body = ("{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"" + message + "\"}")
                .getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = response.bufferFactory().wrap(body);
        return response.writeWith(Mono.just(buffer));
    }

    // Run before the routing filters
    @Override
    public int getOrder() {
        return -1;
    }
}
