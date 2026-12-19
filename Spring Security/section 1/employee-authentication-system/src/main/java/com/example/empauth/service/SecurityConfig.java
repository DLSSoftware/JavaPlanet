package com.example.empauth.service;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;

import java.io.IOException;

/**
 * No UserDetailsService is wired here on purpose: Spring Security automatically
 * uses the single UserDetailsService bean (EmployeeUserDetailsService) together
 * with the PasswordEncoder bean below.
 */
@Configuration
public class SecurityConfig {

    // Used both by HTTP Basic (failed login) and by the exception handling (missing login),
    // so every authentication failure returns the same JSON format.
    private static final AuthenticationEntryPoint ENTRY_POINT = (request, response, ex) ->
            writeJson(response, 401, "Unauthorized", messageFor(ex));

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/error", "/api/public/**", "/api/auth/register").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/employee/**").hasAnyRole("EMPLOYEE", "ADMIN")
                .anyRequest().authenticated())
            .httpBasic(basic -> basic.authenticationEntryPoint(ENTRY_POINT))
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(ENTRY_POINT)
                .accessDeniedHandler((request, response, accessDeniedException) ->
                    writeJson(response, 403, "Forbidden", "You do not have permission to access this resource")));
        return http.build();
    }

    // Each exception is thrown by Spring Security after reading one flag from UserDetails.
    // (For teaching only: in production, avoid telling callers WHY a login failed.)
    private static String messageFor(AuthenticationException ex) {
        if (ex instanceof LockedException) {
            return "Account is locked. Please contact the administrator";
        }
        if (ex instanceof DisabledException) {
            return "Account is disabled. Please contact the administrator";
        }
        if (ex instanceof AccountExpiredException) {
            return "Account has expired. Please contact the administrator";
        }
        if (ex instanceof CredentialsExpiredException) {
            return "Password has expired. Please reset your password";
        }
        if (ex instanceof BadCredentialsException) {
            return "Invalid username or password";
        }
        return "Login credentials are required";
    }

    private static void writeJson(HttpServletResponse response, int status, String error, String message)
            throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"status\":" + status
                + ",\"error\":\"" + error + "\",\"message\":\"" + message + "\"}");
    }
}
