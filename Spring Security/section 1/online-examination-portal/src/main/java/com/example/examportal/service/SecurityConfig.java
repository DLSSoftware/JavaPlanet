package com.example.examportal.service;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.io.IOException;

/**
 * Java-based Spring Security configuration for the Online Examination Portal.
 * Kept in the service package because only four packages are used.
 */
@Configuration
@EnableMethodSecurity   // turns on @PreAuthorize / @PostAuthorize on service methods
public class SecurityConfig {

    // 1. Password hashing
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 2. The security filter chain: which URL needs which login or role
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // CSRF disabled only because this is a REST API tested with Postman
            .csrf(csrf -> csrf.disable())

            // No HTTP session: every request must carry its own credentials
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // URL rules. The FIRST matching rule wins, so specific rules come first.
            .authorizeHttpRequests(auth -> auth
                // public resources ("/error" must be open, or error responses turn into 401)
                .requestMatchers("/error", "/api/public/**", "/api/auth/register").permitAll()
                // admin area
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                // examination pages: HTTP method decides who may call them
                .requestMatchers(HttpMethod.GET, "/api/exams/**").hasAnyRole("STUDENT", "TEACHER", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/exams/**").hasAnyRole("TEACHER", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/exams/**").hasAnyRole("TEACHER", "ADMIN")
                // DELETE needs a login here; ADMIN is enforced by @PreAuthorize in ExamService
                .requestMatchers(HttpMethod.DELETE, "/api/exams/**").authenticated()
                // everything else needs a login
                .anyRequest().authenticated())

            // Login mechanism: HTTP Basic (Authorization header)
            .httpBasic(Customizer.withDefaults())

            // Clear JSON messages instead of empty 401 / 403 responses
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) ->
                    writeJson(response, 401, "Unauthorized", "Valid login credentials are required"))
                .accessDeniedHandler((request, response, accessDeniedException) ->
                    writeJson(response, 403, "Forbidden", "You do not have permission to access this resource")));

        return http.build();
    }

    private static void writeJson(HttpServletResponse response, int status, String error, String message)
            throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"status\":" + status
                + ",\"error\":\"" + error + "\",\"message\":\"" + message + "\"}");
    }
}
