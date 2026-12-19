package com.example.empauth.service;

import com.example.empauth.entity.Employee;
import com.example.empauth.repository.EmployeeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates sample employees on first start: two healthy accounts and four
 * accounts that are locked, disabled, expired or have an expired password.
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
        //                fullName          username  password     email                 department  role        enabled locked expired credsExpired
        employeeRepository.save(create("Admin User",    "admin", "Admin@123", "admin@company.com", "IT",       "ADMIN",    true,  false, false, false));
        employeeRepository.save(create("John Employee", "john",  "John@123",  "john@company.com",  "Sales",    "EMPLOYEE", true,  false, false, false));
        employeeRepository.save(create("Mike Locked",   "mike",  "Mike@123",  "mike@company.com",  "Sales",    "EMPLOYEE", true,  true,  false, false));
        employeeRepository.save(create("Dave Disabled", "dave",  "Dave@123",  "dave@company.com",  "Support",  "EMPLOYEE", false, false, false, false));
        employeeRepository.save(create("Eva Password",  "eva",   "Eva@123",   "eva@company.com",   "Finance",  "EMPLOYEE", true,  false, false, true));
        employeeRepository.save(create("Olga Expired",  "olga",  "Olga@123",  "olga@company.com",  "HR",       "EMPLOYEE", true,  false, true,  false));
    }

    private Employee create(String fullName, String username, String rawPassword, String email,
                            String department, String role, boolean enabled, boolean locked,
                            boolean expired, boolean credentialsExpired) {
        Employee employee = new Employee();
        employee.setFullName(fullName);
        employee.setUsername(username);
        employee.setPassword(passwordEncoder.encode(rawPassword));
        employee.setEmail(email);
        employee.setDepartment(department);
        employee.setRole(role);
        employee.setEnabled(enabled);
        employee.setAccountLocked(locked);
        employee.setAccountExpired(expired);
        employee.setCredentialsExpired(credentialsExpired);
        return employee;
    }
}
