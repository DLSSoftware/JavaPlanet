package com.example.employeeportal.service;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Custom FILTER 1: placed BEFORE BasicAuthenticationFilter.
 * It sees every request before any authentication happens and
 * sees the final response status after the whole chain has finished.
 * (Not annotated with @Component on purpose, so it runs only inside the security chain.)
 */
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        log.info("[FILTER 1 - RequestLoggingFilter] Incoming request: {} {}",
                request.getMethod(), request.getRequestURI());

        filterChain.doFilter(request, response);   // pass the request to the next filter

        log.info("[FILTER 1 - RequestLoggingFilter] Response status: {} for {} {}",
                response.getStatus(), request.getMethod(), request.getRequestURI());
    }
}
