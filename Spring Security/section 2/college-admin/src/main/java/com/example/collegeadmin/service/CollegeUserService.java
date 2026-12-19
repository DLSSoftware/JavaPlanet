package com.example.collegeadmin.service;

import com.example.collegeadmin.entity.CollegeUser;
import com.example.collegeadmin.repository.CollegeUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class CollegeUserService implements UserDetailsService {

    private static final Set<String> ROLES = Set.of("ADMIN", "PRINCIPAL", "FACULTY", "STUDENT");

    private final CollegeUserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public CollegeUserService(CollegeUserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    // Loads the user and converts the role to the authority ROLE_<role>
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        CollegeUser user = repository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole())
                .disabled(!user.isEnabled())
                .build();
    }

    public CollegeUser register(CollegeUser user) {
        if (repository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Username already exists: " + user.getUsername());
        }
        String role = user.getRole().toUpperCase();
        if (!ROLES.contains(role)) {
            throw new IllegalArgumentException("Role must be one of " + ROLES);
        }
        user.setRole(role);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return repository.save(user);
    }

    public List<CollegeUser> findAll() {
        return repository.findAll();
    }

    public CollegeUser findByUsername(String username) {
        return repository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    public void createDefaultUsers() {
        seed("College Admin", "admin", "admin123", "ADMIN");
        seed("Dr. Principal", "principal", "principal123", "PRINCIPAL");
        seed("Prof. Faculty One", "faculty1", "faculty123", "FACULTY");
        seed("Student One", "student1", "student123", "STUDENT");
    }

    private void seed(String fullName, String username, String password, String role) {
        if (!repository.existsByUsername(username)) {
            register(new CollegeUser(fullName, username, password, role));
        }
    }
}
