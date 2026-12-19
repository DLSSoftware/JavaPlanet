package com.example.employeeportal.service;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Custom FILTER 2: placed AFTER BasicAuthenticationFilter.
 * At this point the SecurityContext already holds the logged-in employee
 * (if valid credentials were sent), so we can audit who is making the request.
 */
public class AuthenticationAuditFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationAuditFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.isAuthenticated()) {
            log.info("[FILTER 2 - AuthenticationAuditFilter] Authenticated employee: {} with authorities {}",
                    authentication.getName(), authentication.getAuthorities());
        } else {
            log.info("[FILTER 2 - AuthenticationAuditFilter] No credentials supplied, request is still anonymous");
        }

        filterChain.doFilter(request, response);
    }
}
