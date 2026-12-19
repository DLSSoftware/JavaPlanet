package com.example.shopsecurity.service;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Filter 2: allows only a limited number of requests per client IP in a time window.
 * Too many requests -> 429 before any login check happens.
 */
public class RateLimitFilter extends OncePerRequestFilter {

    private static class Window {
        long start;
        int count;

        Window(long start) {
            this.start = start;
        }
    }

    private final int maxRequests;
    private final long windowMillis;
    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    public RateLimitFilter(int maxRequests, int windowSeconds) {
        this.maxRequests = maxRequests;
        this.windowMillis = windowSeconds * 1000L;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        long now = System.currentTimeMillis();
        Window window = windows.computeIfAbsent(request.getRemoteAddr(), ip -> new Window(now));

        boolean allowed;
        synchronized (window) {
            if (now - window.start > windowMillis) {
                window.start = now;
                window.count = 0;
            }
            window.count++;
            allowed = window.count <= maxRequests;
        }

        if (!allowed) {
            response.setStatus(429);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Too many requests. Try again later\"}");
            return;                       // chain stops here
        }
        chain.doFilter(request, response);
    }
}
