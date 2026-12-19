package com.example.branchlogin.service;

import com.example.branchlogin.entity.Branch;
import com.example.branchlogin.entity.Employee;
import com.example.branchlogin.repository.BranchRepository;
import com.example.branchlogin.repository.EmployeeRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final BranchRepository branchRepository;
    private final PasswordEncoder passwordEncoder;

    public EmployeeService(EmployeeRepository employeeRepository,
                           BranchRepository branchRepository,
                           PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.branchRepository = branchRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<Employee> findEmployee(String username) {
        return employeeRepository.findByUsername(username);
    }

    public Optional<Branch> findBranch(String branchCode) {
        return branchRepository.findByBranchCode(branchCode);
    }

    public List<Branch> findAllBranches() {
        return branchRepository.findAll();
    }

    public List<Employee> findByBranch(String branchCode) {
        return employeeRepository.findByBranchCode(branchCode);
    }

    // Counts a wrong password and locks the account when the
    // employee's own branch limit is reached
    @Transactional
    public void recordFailedAttempt(String username) {
        employeeRepository.findByUsername(username).ifPresent(employee -> {
            int max = branchRepository.findByBranchCode(employee.getBranchCode())
                    .map(Branch::getMaxFailedAttempts)
                    .orElse(3);
            employee.setFailedAttempts(employee.getFailedAttempts() + 1);
            if (employee.getFailedAttempts() >= max) {
                employee.setLocked(true);
            }
            employeeRepository.save(employee);
        });
    }

    @Transactional
    public void resetFailedAttempts(String username) {
        employeeRepository.findByUsername(username).ifPresent(employee -> {
            if (employee.getFailedAttempts() > 0) {
                employee.setFailedAttempts(0);
                employeeRepository.save(employee);
            }
        });
    }

    // A manager can unlock only employees of his own branch
    @Transactional
    public Employee unlock(String managerUsername, String targetUsername) {
        Employee manager = employeeRepository.findByUsername(managerUsername)
                .orElseThrow(() -> new IllegalArgumentException("Manager not found"));
        Employee target = employeeRepository.findByUsername(targetUsername)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found: " + targetUsername));

        if (!manager.getBranchCode().equals(target.getBranchCode())) {
            throw new IllegalArgumentException("You can unlock only employees of your own branch");
        }
        target.setLocked(false);
        target.setFailedAttempts(0);
        return employeeRepository.save(target);
    }

    public void createDefaultData() {
        seedBranch("HYD", "Hyderabad", true, 5);
        seedBranch("BLR", "Bangalore", true, 3);
        seedBranch("CHN", "Chennai", false, 3);      // inactive branch

        seedEmployee("Hyd Employee", "emp101", "emp123", "EMPLOYEE", "HYD");
        seedEmployee("Hyd Manager", "mgr101", "mgr123", "MANAGER", "HYD");
        seedEmployee("Blr Employee", "emp201", "emp456", "EMPLOYEE", "BLR");
        seedEmployee("Blr Manager", "mgr201", "mgr456", "MANAGER", "BLR");
        seedEmployee("Chn Employee", "emp301", "emp789", "EMPLOYEE", "CHN");
    }

    private void seedBranch(String code, String name, boolean active, int maxFailedAttempts) {
        if (!branchRepository.existsByBranchCode(code)) {
            branchRepository.save(new Branch(code, name, active, maxFailedAttempts));
        }
    }

    private void seedEmployee(String fullName, String username, String password, String role, String branchCode) {
        if (!employeeRepository.existsByUsername(username)) {
            employeeRepository.save(new Employee(fullName, username, passwordEncoder.encode(password), role, branchCode));
        }
    }
}
