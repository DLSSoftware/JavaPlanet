package com.example.securehealthcare.service;

import com.example.securehealthcare.repository.AppUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** Brute-force protection: lock the account for 15 minutes after 3 wrong passwords. */
@Service
public class LoginAttemptService {

    private static final Logger log = LoggerFactory.getLogger("SECURITY");
    private static final int MAX_ATTEMPTS = 3;
    private static final long LOCK_MINUTES = 15;

    private final AppUserRepository userRepository;

    public LoginAttemptService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @EventListener
    @Transactional
    public void onFailure(AuthenticationFailureBadCredentialsEvent event) {
        String username = event.getAuthentication().getName();
        userRepository.findByUsername(username).ifPresent(user -> {
            int attempts = user.getFailedAttempts() + 1;
            if (attempts >= MAX_ATTEMPTS) {
                user.setLockUntil(LocalDateTime.now().plusMinutes(LOCK_MINUTES));
                user.setFailedAttempts(0);
                log.warn("ACCOUNT_LOCKED user={}", clean(username));
            } else {
                user.setFailedAttempts(attempts);
                log.warn("LOGIN_FAILED user={} attempts={}", clean(username), attempts);
            }
            userRepository.save(user);
        });
    }

    @EventListener
    @Transactional
    public void onSuccess(AuthenticationSuccessEvent event) {
        userRepository.findByUsername(event.getAuthentication().getName()).ifPresent(user -> {
            if (user.getFailedAttempts() > 0) {
                user.setFailedAttempts(0);
                userRepository.save(user);
            }
        });
    }

    // Remove line breaks so an attacker cannot forge fake log lines
    private String clean(String value) {
        return value == null ? "" : value.replaceAll("[\\r\\n]", "_");
    }
}
