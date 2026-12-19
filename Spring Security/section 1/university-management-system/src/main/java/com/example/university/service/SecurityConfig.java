package com.example.university.service;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.io.IOException;

/**
 * Security configuration. Kept in the service package because only four packages are used.
 *
 *  AUTHENTICATION  = proving who you are      -> failure gives 401 Unauthorized
 *  AUTHORIZATION   = what you are allowed to do -> failure gives 403 Forbidden
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // AUTHORIZATION rules (checked only after authentication succeeded)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/error", "/api/public/**", "/api/auth/register").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/faculty/**").hasAnyRole("FACULTY", "ADMIN")
                .requestMatchers("/api/student/**").hasRole("STUDENT")
                .anyRequest().authenticated())

            // AUTHENTICATION mechanism: HTTP Basic (username and password in the header)
            .httpBasic(Customizer.withDefaults())

            .exceptionHandling(ex -> ex
                // Not logged in, or wrong username / password
                .authenticationEntryPoint((request, response, authException) ->
                    writeJson(response, 401, "Unauthorized",
                        "Authentication failed - login credentials are missing or incorrect"))
                // Logged in, but the role is not allowed to do this
                .accessDeniedHandler((request, response, accessDeniedException) ->
                    writeJson(response, 403, "Forbidden",
                        "Authorization failed - your role is not allowed to access this resource")));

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
