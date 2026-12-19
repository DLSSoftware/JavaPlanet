package com.example.productionreadyapp;

import com.example.productionreadyapp.service.SecurityEventLogger;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.catalina.connector.Connector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.autoconfigure.security.servlet.EndpointRequest;
import org.springframework.boot.actuate.health.HealthEndpoint;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   SecurityEventLogger securityEvents) throws Exception {
        http
            // HTTPS only: a plain http request is redirected to https
            .requiresChannel(channel -> channel.anyRequest().requiresSecure())
            // Stateless API with HTTP Basic (no cookies), so CSRF is not needed
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .headers(headers -> headers
                .contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'none'; frame-ancestors 'none'"))
                .frameOptions(frame -> frame.deny())
                .httpStrictTransportSecurity(hsts -> hsts.includeSubDomains(true).maxAgeInSeconds(31536000))
                .referrerPolicy(referrer -> referrer
                        .policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER)))
            .authorizeHttpRequests(auth -> auth
                // health (and liveness/readiness) is open for the load balancer / Kubernetes probes
                .requestMatchers(EndpointRequest.to(HealthEndpoint.class)).permitAll()
                // every other actuator endpoint needs the OPS role
                .requestMatchers(EndpointRequest.toAnyEndpoint()).hasRole("OPS")
                .requestMatchers("/error").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/invoices").hasRole("ADMIN")
                .requestMatchers("/api/**").hasAnyRole("USER", "ADMIN")
                // deny by default: anything not listed above is blocked
                .anyRequest().denyAll())
            .exceptionHandling(handling -> handling
                .accessDeniedHandler((request, response, exception) -> {
                    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                    securityEvents.accessDenied(auth == null ? "anonymous" : auth.getName(),
                            request.getMethod(), request.getRequestURI());
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                }))
            .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    /** Opens plain HTTP on port 8080 only to redirect it to HTTPS. Turn off with app.http-redirect.enabled=false
     *  when a load balancer already terminates TLS. */
    @Bean
    @ConditionalOnProperty(name = "app.http-redirect.enabled", havingValue = "true", matchIfMissing = true)
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> httpRedirectConnector(
            @Value("${server.port}") int httpsPort) {
        return factory -> {
            Connector connector = new Connector(TomcatServletWebServerFactory.DEFAULT_PROTOCOL);
            connector.setScheme("http");
            connector.setPort(8080);
            connector.setSecure(false);
            connector.setRedirectPort(httpsPort);
            factory.addAdditionalTomcatConnectors(connector);
        };
    }
}
