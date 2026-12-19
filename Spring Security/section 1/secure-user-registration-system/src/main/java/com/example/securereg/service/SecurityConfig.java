package com.example.securereg.service;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;

import java.io.IOException;

@Configuration
public class SecurityConfig {

    // Used by HTTP Basic (wrong username / password) and by exception handling (no login sent),
    // so every authentication failure returns the same JSON message.
    private static final AuthenticationEntryPoint ENTRY_POINT = (request, response, ex) ->
            writeJson(response, 401, "Unauthorized", "Invalid username or password");

    /**
     * THE most important bean of this topic. Spring Security uses this encoder
     * for every password it checks. The cost factor comes from application.properties.
     */
    @Bean
    public PasswordEncoder passwordEncoder(@Value("${app.security.bcrypt-strength:10}") int strength) {
        return new BCryptPasswordEncoder(strength);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/error", "/api/public/**", "/api/auth/**").permitAll()
                .anyRequest().authenticated())
            .httpBasic(basic -> basic.authenticationEntryPoint(ENTRY_POINT))
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(ENTRY_POINT)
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
