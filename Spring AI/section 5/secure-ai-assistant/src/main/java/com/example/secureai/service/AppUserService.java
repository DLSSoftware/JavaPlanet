package com.example.secureai.service;

import com.example.secureai.entity.AppUser;
import com.example.secureai.repository.AppUserRepository;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AppUserService {

    private static final Set<String> VALID_ROLES = Set.of("EMPLOYEE", "MANAGER", "ADMIN");

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AppUserService(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Public self-registration: always creates an EMPLOYEE. */
    public AppUser register(AppUser request) {
        request.setRole("EMPLOYEE");
        return save(request);
    }

    /** Admin-only creation: the admin chooses the role. */
    public AppUser createWithRole(AppUser request) {
        String role = request.getRole() == null ? "" : request.getRole().trim().toUpperCase();
        if (!VALID_ROLES.contains(role)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role must be EMPLOYEE, MANAGER or ADMIN");
        }
        request.setRole(role);
        return save(request);
    }

    public List<AppUser> findAll() {
        return userRepository.findAll();
    }

    private AppUser save(AppUser user) {
        if (user.getUsername() == null || user.getUsername().isBlank()
                || user.getPassword() == null || user.getPassword().length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Username is required and password must have at least 6 characters");
        }
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }
        user.setId(null);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }
}
