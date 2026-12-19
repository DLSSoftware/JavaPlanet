package com.example.bankingsecurity.service;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security rules for the Online Banking application.
 * Kept in the service package because only four packages are used.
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
            // CSRF is disabled only to keep Postman testing simple in this introduction
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/register", "/api/public/**").permitAll()
                .requestMatchers("/api/account/**").hasRole("CUSTOMER")
                .anyRequest().authenticated())
            .httpBasic(Customizer.withDefaults())   // for Postman / API clients
            .formLogin(Customizer.withDefaults());  // login page at /login for browsers
        return http.build();
    }
}
