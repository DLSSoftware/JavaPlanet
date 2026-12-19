package com.example.university.service;

import com.example.university.entity.UserAccount;
import com.example.university.repository.UserAccountRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class UserAccountService implements UserDetailsService {

    private static final Set<String> VALID_ROLES = Set.of("ADMIN", "FACULTY", "STUDENT");

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public UserAccountService(UserAccountRepository userAccountRepository, PasswordEncoder passwordEncoder) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ---------- AUTHENTICATION: who are you? ----------

    // Called by Spring Security during login to load the user from MySQL
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAccount user = userAccountRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        return User.withUsername(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole())
                .build();
    }

    // Public self-registration: always creates a STUDENT
    public UserAccount register(UserAccount user) {
        return save(user, "STUDENT");
    }

    // Admin creates any kind of account (ADMIN, FACULTY or STUDENT)
    public UserAccount createByAdmin(UserAccount user) {
        String role = user.getRole() == null ? "" : user.getRole().trim().toUpperCase();
        if (!VALID_ROLES.contains(role)) {
            throw new IllegalArgumentException("role must be ADMIN, FACULTY or STUDENT");
        }
        return save(user, role);
    }

    // ---------- AUTHORIZATION: what are you allowed to do? ----------

    public List<UserAccount> getAll() {
        return userAccountRepository.findAll();
    }

    public List<UserAccount> getByRole(String role) {
        return userAccountRepository.findByRole(role);
    }

    public Optional<UserAccount> findByUsername(String username) {
        return userAccountRepository.findByUsername(username);
    }

    // DATA-LEVEL AUTHORIZATION: ADMIN and FACULTY can open any profile,
    // everybody else can open only their own profile.
    @PreAuthorize("hasAnyRole('ADMIN','FACULTY') or #username == authentication.name")
    public Optional<UserAccount> getProfile(String username) {
        return userAccountRepository.findByUsername(username);
    }

    private UserAccount save(UserAccount user, String role) {
        if (isBlank(user.getFullName()) || isBlank(user.getUsername()) || isBlank(user.getPassword())
                || isBlank(user.getEmail()) || isBlank(user.getDepartment())) {
            throw new IllegalArgumentException("fullName, username, password, email and department are required");
        }
        if (userAccountRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userAccountRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }
        user.setId(null);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(role);
        return userAccountRepository.save(user);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
