package com.example.employeeportal.service;

import com.example.employeeportal.entity.Employee;
import com.example.employeeportal.repository.EmployeeRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Business logic for employees. Because it implements UserDetailsService,
 * Spring Security's DaoAuthenticationProvider calls loadUserByUsername()
 * to fetch the employee from MySQL during authentication.
 */
@Service
public class EmployeeService implements UserDetailsService {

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
        employee.setRole("EMPLOYEE");   // self-registration always creates a plain employee
        return employeeRepository.save(employee);
    }

    public Employee getByUsername(String username) {
        return employeeRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Employee not found: " + username));
    }

    public List<Employee> getAll() {
        return employeeRepository.findAll();
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Employee employee = getByUsername(username);
        return User.withUsername(employee.getUsername())
                .password(employee.getPassword())
                .roles(employee.getRole())
                .build();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
