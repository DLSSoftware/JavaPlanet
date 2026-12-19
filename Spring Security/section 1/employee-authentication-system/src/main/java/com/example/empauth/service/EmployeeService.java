package com.example.empauth.service;

import com.example.empauth.entity.Employee;
import com.example.empauth.repository.EmployeeRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    public EmployeeService(EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Employee register(Employee employee) {
        if (isBlank(employee.getFullName()) || isBlank(employee.getUsername())
                || isBlank(employee.getPassword()) || isBlank(employee.getEmail())
                || isBlank(employee.getDepartment())) {
            throw new IllegalArgumentException("fullName, username, password, email and department are required");
        }
        if (employeeRepository.existsByUsername(employee.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (employeeRepository.existsByEmail(employee.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }

        employee.setId(null);
        employee.setPassword(passwordEncoder.encode(employee.getPassword()));
        employee.setRole("EMPLOYEE");            // self-registration always creates a plain employee
        employee.setEnabled(true);               // the account flags are always reset
        employee.setAccountLocked(false);
        employee.setAccountExpired(false);
        employee.setCredentialsExpired(false);
        return employeeRepository.save(employee);
    }

    public List<Employee> getAll() {
        return employeeRepository.findAll();
    }

    // Admin changes the account-status flags that UserDetails exposes to Spring Security
    public Optional<Employee> updateStatus(String username, Map<String, Boolean> changes) {
        return employeeRepository.findByUsername(username).map(employee -> {
            if (changes.containsKey("enabled")) {
                employee.setEnabled(Boolean.TRUE.equals(changes.get("enabled")));
            }
            if (changes.containsKey("accountLocked")) {
                employee.setAccountLocked(Boolean.TRUE.equals(changes.get("accountLocked")));
            }
            if (changes.containsKey("accountExpired")) {
                employee.setAccountExpired(Boolean.TRUE.equals(changes.get("accountExpired")));
            }
            if (changes.containsKey("credentialsExpired")) {
                employee.setCredentialsExpired(Boolean.TRUE.equals(changes.get("credentialsExpired")));
            }
            return employeeRepository.save(employee);
        });
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
