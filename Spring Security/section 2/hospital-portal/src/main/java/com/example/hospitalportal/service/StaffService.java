package com.example.hospitalportal.service;

import com.example.hospitalportal.entity.Staff;
import com.example.hospitalportal.repository.StaffRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class StaffService implements UserDetailsService {

    private static final Set<String> ROLES = Set.of("ADMIN", "DOCTOR", "NURSE", "RECEPTIONIST");

    private final StaffRepository staffRepository;
    private final PasswordEncoder passwordEncoder;

    public StaffService(StaffRepository staffRepository, PasswordEncoder passwordEncoder) {
        this.staffRepository = staffRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Called by Spring Security when the login form is submitted
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Staff staff = staffRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Staff not found: " + username));

        return User.builder()
                .username(staff.getUsername())
                .password(staff.getPassword())
                .roles(staff.getRole())
                .disabled(!staff.isEnabled())
                .build();
    }

    public Staff register(Staff staff) {
        if (staffRepository.existsByUsername(staff.getUsername())) {
            throw new IllegalArgumentException("Username already exists: " + staff.getUsername());
        }
        String role = staff.getRole().toUpperCase();
        if (!ROLES.contains(role)) {
            throw new IllegalArgumentException("Role must be one of " + ROLES);
        }
        staff.setRole(role);
        staff.setPassword(passwordEncoder.encode(staff.getPassword()));
        return staffRepository.save(staff);
    }

    public List<Staff> findAll() {
        return staffRepository.findAll();
    }

    public Staff findByUsername(String username) {
        return staffRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Staff not found: " + username));
    }

    public void createDefaultStaff() {
        if (!staffRepository.existsByUsername("admin")) {
            register(new Staff("System Administrator", "admin", "admin123", "ADMIN"));
        }
        if (!staffRepository.existsByUsername("drsmith")) {
            register(new Staff("Dr. John Smith", "drsmith", "doctor123", "DOCTOR"));
        }
    }
}
