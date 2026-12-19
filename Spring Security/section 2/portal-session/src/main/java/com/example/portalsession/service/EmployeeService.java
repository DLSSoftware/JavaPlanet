package com.example.portalsession.service;

import com.example.portalsession.entity.Employee;
import com.example.portalsession.repository.EmployeeRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class EmployeeService implements UserDetailsService {

    private final EmployeeRepository repository;
    private final PasswordEncoder passwordEncoder;

    public EmployeeService(EmployeeRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    // The User object returned here becomes the principal that the session registry tracks
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Employee employee = repository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Employee not found: " + username));

        return User.builder()
                .username(employee.getUsername())
                .password(employee.getPassword())
                .roles(employee.getRole())
                .build();
    }

    public Employee findByUsername(String username) {
        return repository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Employee not found: " + username));
    }

    public void createDefaultEmployees() {
        seed("John Carter", "john", "john123", "EMPLOYEE", "Engineering", 12);
        seed("Priya Nair", "priya", "priya123", "EMPLOYEE", "HR", 9);
        seed("Portal Admin", "admin", "admin123", "ADMIN", "IT", 15);
    }

    private void seed(String fullName, String username, String password, String role,
                      String department, int leaveBalance) {
        if (!repository.existsByUsername(username)) {
            repository.save(new Employee(fullName, username, passwordEncoder.encode(password),
                    role, department, leaveBalance));
        }
    }
}
