package com.example.employeeportal.controller;

import jakarta.servlet.Filter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Shows the real, ordered list of security filters that Spring Security
 * applies to every request (the content of the SecurityFilterChain).
 */
@RestController
@RequestMapping("/api/security")
public class SecurityInfoController {

    private final FilterChainProxy filterChainProxy;

    public SecurityInfoController(@Qualifier("springSecurityFilterChain") Filter springSecurityFilterChain) {
        this.filterChainProxy = (FilterChainProxy) springSecurityFilterChain;
    }

    @GetMapping("/filter-chain")
    public List<String> filterChain() {
        return filterChainProxy.getFilterChains().stream()
                .map(SecurityFilterChain::getFilters)
                .flatMap(List::stream)
                .map(filter -> filter.getClass().getSimpleName())
                .toList();
    }
}
