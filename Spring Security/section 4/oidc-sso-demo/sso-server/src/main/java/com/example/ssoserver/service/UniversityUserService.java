package com.example.ssoserver.service;

import com.example.ssoserver.entity.UniversityUser;
import com.example.ssoserver.repository.UniversityUserRepository;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class UniversityUserService {

    private final UniversityUserRepository userRepository;
    private final PasswordEncoder passwordEncoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();

    public UniversityUserService(UniversityUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void seedSampleUsers() {
        if (userRepository.count() > 0) {
            return;
        }
        create("student1", "student123", "Ravi Kumar", "ravi.kumar@university.edu", "STUDENT", "Computer Science");
        create("faculty1", "faculty123", "Dr. Meena Rao", "meena.rao@university.edu", "FACULTY", "Computer Science");
        create("admin1", "admin123", "Suresh Varma", "suresh.varma@university.edu", "ADMIN", "Administration");
    }

    private void create(String username, String rawPassword, String fullName,
                        String email, String role, String department) {
        UniversityUser user = new UniversityUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));   // stored as {bcrypt}...
        user.setFullName(fullName);
        user.setEmail(email);
        user.setRole(role);
        user.setDepartment(department);
        user.setEnabled(true);
        userRepository.save(user);
    }

    // Users without the password field
    public List<Map<String, Object>> findAllUsers() {
        return userRepository.findAll().stream().map(u -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", u.getId());
            row.put("username", u.getUsername());
            row.put("fullName", u.getFullName());
            row.put("email", u.getEmail());
            row.put("role", u.getRole());
            row.put("department", u.getDepartment());
            return row;
        }).toList();
    }
}
