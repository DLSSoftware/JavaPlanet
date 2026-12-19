package com.example.employeeportal.service;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

/**
 * Builds the SecurityFilterChain: the ordered list of security filters
 * that every HTTP request passes through.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // CSRF is disabled only to keep Postman testing simple
            .csrf(csrf -> csrf.disable())
            // STATELESS: no session is kept, so every request goes through the full filter chain
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // Rules are checked by AuthorizationFilter (the last filter). First matching rule wins.
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/register", "/api/public/**").permitAll()
                .requestMatchers("/api/portal/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/portal/manager/**").hasAnyRole("MANAGER", "ADMIN")
                .requestMatchers("/api/portal/**").hasAnyRole("EMPLOYEE", "MANAGER", "ADMIN")
                .anyRequest().authenticated())
            // Adds BasicAuthenticationFilter to the chain
            .httpBasic(Customizer.withDefaults())
            // Our own filters, positioned relative to BasicAuthenticationFilter
            .addFilterBefore(new RequestLoggingFilter(), BasicAuthenticationFilter.class)
            .addFilterAfter(new AuthenticationAuditFilter(), BasicAuthenticationFilter.class);
        return http.build();
    }
}
