package com.example.googlelogin;

import com.example.googlelogin.service.GoogleUserService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@SpringBootApplication
public class GoogleLoginDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(GoogleLoginDemoApplication.class, args);
    }

    // Security rules are kept here so the project needs only the four packages
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   GoogleUserService googleUserService) throws Exception {
        http
            .csrf(csrf -> csrf.disable())   // disabled only to keep Postman testing simple
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/error", "/login/**", "/oauth2/**").permitAll()
                .requestMatchers("/api/faculty/**").hasRole("FACULTY")
                .anyRequest().authenticated())
            .oauth2Login(oauth -> oauth
                .defaultSuccessUrl("/dashboard", true)
                .userInfoEndpoint(userInfo -> userInfo.oidcUserService(googleUserService)))
            .logout(logout -> logout.logoutSuccessUrl("/"));
        return http.build();
    }
}
