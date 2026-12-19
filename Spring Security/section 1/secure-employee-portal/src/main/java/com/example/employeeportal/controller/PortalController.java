package com.example.employeeportal.controller;

import com.example.employeeportal.entity.Employee;
import com.example.employeeportal.service.EmployeeService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Protected portal URLs. The role needed for each URL is decided by
 * AuthorizationFilter using the rules in SecurityConfig.
 */
@RestController
@RequestMapping("/api/portal")
public class PortalController {

    private final EmployeeService employeeService;

    public PortalController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // Any logged-in role: shows what is stored inside the SecurityContext
    @GetMapping("/whoami")
    public Map<String, Object> whoAmI() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("name", authentication.getName());
        result.put("authenticationType", authentication.getClass().getSimpleName());
        result.put("principalType", authentication.getPrincipal().getClass().getSimpleName());
        result.put("authorities", authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).toList());
        result.put("authenticated", authentication.isAuthenticated());
        return result;
    }

    // EMPLOYEE, MANAGER, ADMIN
    @GetMapping("/employee/dashboard")
    public Map<String, Object> employeeDashboard(Authentication authentication) {
        Employee employee = employeeService.getByUsername(authentication.getName());
        return Map.of(
                "message", "Welcome to the employee dashboard, " + employee.getFullName(),
                "department", employee.getDepartment(),
                "role", employee.getRole());
    }

    // MANAGER, ADMIN
    @GetMapping("/manager/reports")
    public Map<String, String> managerReports(Authentication authentication) {
        return Map.of(
                "message", "Team performance reports for manager access",
                "requestedBy", authentication.getName());
    }

    // ADMIN only
    @GetMapping("/admin/employees")
    public List<Employee> allEmployees() {
        return employeeService.getAll();
    }
}
