package com.example.employeeportal.service;

import com.example.employeeportal.entity.Employee;
import com.example.employeeportal.repository.EmployeeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates three sample users (ADMIN, MANAGER, EMPLOYEE) the first time the
 * application starts, so every role can be tested immediately.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (employeeRepository.count() > 0) {
            return;
        }
        employeeRepository.save(create("Admin User", "admin", "Admin@123", "admin@company.com", "IT", "ADMIN"));
        employeeRepository.save(create("Maya Manager", "manager", "Manager@123", "manager@company.com", "Sales", "MANAGER"));
        employeeRepository.save(create("John Employee", "john", "John@123", "john@company.com", "Sales", "EMPLOYEE"));
    }

    private Employee create(String fullName, String username, String rawPassword,
                            String email, String department, String role) {
        Employee employee = new Employee();
        employee.setFullName(fullName);
        employee.setUsername(username);
        employee.setPassword(passwordEncoder.encode(rawPassword));
        employee.setEmail(email);
        employee.setDepartment(department);
        employee.setRole(role);
        return employee;
    }
}
