package com.example.portalsession.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.HttpSessionEventPublisher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Keeps the list of active sessions of every user
    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    // Tells the registry when a session ends (logout or timeout), otherwise it keeps dead sessions
    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
            SessionRegistry sessionRegistry,
            @Value("${app.session.max-per-user}") int maxSessions,
            @Value("${app.session.prevent-login}") boolean preventLogin) throws Exception {

        http
            .csrf(csrf -> csrf.disable())   // so the URLs can be tested from Postman
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/session-invalid", "/session-expired").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .defaultSuccessUrl("/api/profile", true)
                .failureUrl("/login?error")
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll())
            .sessionManagement(session -> {
                // request carries a timed-out or unknown session id
                session.invalidSessionUrl("/session-invalid");
                // new session id after login (protects against session fixation)
                session.sessionFixation(fixation -> fixation.changeSessionId());
                // concurrent login control
                session.maximumSessions(maxSessions)
                       .maxSessionsPreventsLogin(preventLogin)
                       .expiredUrl("/session-expired")     // where an expired session is sent
                       .sessionRegistry(sessionRegistry);
            });

        return http.build();
    }
}
