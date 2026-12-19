package com.example.shopsecurity.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
            @Value("${app.api-key}") String apiKey,
            @Value("${app.rate-limit.max-requests}") int maxRequests,
            @Value("${app.rate-limit.window-seconds}") int windowSeconds) throws Exception {

        RequestLoggingFilter loggingFilter = new RequestLoggingFilter();
        RateLimitFilter rateLimitFilter = new RateLimitFilter(maxRequests, windowSeconds);
        ApiKeyFilter apiKeyFilter = new ApiKeyFilter(apiKey);

        http
            .csrf(csrf -> csrf.disable())   // REST API tested with Postman
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Custom filters. Order of execution:
            // RequestLoggingFilter -> RateLimitFilter -> ApiKeyFilter -> BasicAuthenticationFilter
            .addFilterBefore(loggingFilter, BasicAuthenticationFilter.class)
            .addFilterAfter(rateLimitFilter, RequestLoggingFilter.class)
            .addFilterAfter(apiKeyFilter, RateLimitFilter.class)

            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/api/products", "/api/products/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/products").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/orders").hasRole("CUSTOMER")
                .requestMatchers(HttpMethod.GET, "/api/orders/my").hasRole("CUSTOMER")
                .requestMatchers(HttpMethod.GET, "/api/orders").hasRole("ADMIN")
                .anyRequest().authenticated())
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
