package com.example.empauth.controller;

import com.example.empauth.entity.Employee;
import com.example.empauth.service.EmployeeUserDetails;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

// EMPLOYEE and ADMIN (rule "/api/employee/**" in SecurityConfig)
@RestController
@RequestMapping("/api/employee")
public class EmployeeController {

    // @AuthenticationPrincipal injects the EmployeeUserDetails object that
    // EmployeeUserDetailsService loaded during login (no extra database call).
    @GetMapping("/me")
    public Map<String, Object> me(@AuthenticationPrincipal EmployeeUserDetails principal) {
        Employee employee = principal.getEmployee();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("principalType", principal.getClass().getSimpleName());
        result.put("username", principal.getUsername());
        result.put("fullName", employee.getFullName());
        result.put("email", employee.getEmail());
        result.put("department", employee.getDepartment());
        result.put("authorities", principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).toList());
        result.put("enabled", principal.isEnabled());
        result.put("accountNonLocked", principal.isAccountNonLocked());
        result.put("accountNonExpired", principal.isAccountNonExpired());
        result.put("credentialsNonExpired", principal.isCredentialsNonExpired());
        return result;
    }
}
