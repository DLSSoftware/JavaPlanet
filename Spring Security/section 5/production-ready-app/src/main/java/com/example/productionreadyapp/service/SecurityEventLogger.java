package com.example.productionreadyapp.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.stereotype.Service;

/**
 * Security logging + monitoring:
 * every important security event is written to logs/security.log and counted as a metric
 * (visible at /actuator/metrics and /actuator/prometheus).
 */
@Service
public class SecurityEventLogger {

    private static final Logger log = LoggerFactory.getLogger("SECURITY");

    private final Counter loginFailures;
    private final Counter accessDenied;

    public SecurityEventLogger(MeterRegistry registry) {
        this.loginFailures = Counter.builder("app.security.login.failures")
                .description("Number of failed login attempts")
                .register(registry);
        this.accessDenied = Counter.builder("app.security.access.denied")
                .description("Number of requests denied because of missing permission")
                .register(registry);
    }

    @EventListener
    public void onBadCredentials(AuthenticationFailureBadCredentialsEvent event) {
        loginFailures.increment();
        log.warn("LOGIN_FAILED user={}", clean(event.getAuthentication().getName()));
    }

    public void accessDenied(String username, String method, String uri) {
        accessDenied.increment();
        log.warn("ACCESS_DENIED user={} method={} uri={}", clean(username), clean(method), clean(uri));
    }

    // Remove line breaks so an attacker cannot forge fake log lines
    private String clean(String value) {
        return value == null ? "" : value.replaceAll("[\\r\\n]", "_");
    }
}
