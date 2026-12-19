package com.example.ldapdirectory.controller;

import com.example.ldapdirectory.entity.AccessLog;
import com.example.ldapdirectory.entity.Employee;
import com.example.ldapdirectory.service.DirectoryService;
import com.example.ldapdirectory.service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class EmployeeController {

    private final DirectoryService directoryService;
    private final EmployeeService employeeService;

    public EmployeeController(DirectoryService directoryService, EmployeeService employeeService) {
        this.directoryService = directoryService;
        this.employeeService = employeeService;
    }

    // ---------- any employee (group EMPLOYEE) ----------

    // Who am I? LDAP details + roles from LDAP groups + profile from MySQL
    @GetMapping("/api/me")
    public Map<String, Object> me(Authentication authentication) {
        List<String> roles = new ArrayList<>();
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            roles.add(authority.getAuthority());
        }
        employeeService.log(authentication.getName(), "VIEW_PROFILE");

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("username", authentication.getName());
        response.put("roles", roles);
        response.put("ldapEntry", directoryService.findByUid(authentication.getName()));
        response.put("profile", employeeService.findByEmpId(authentication.getName()));
        return response;
    }

    // Employee directory stored in MySQL, optional filter ?department=Engineering
    @GetMapping("/api/employees")
    public List<Employee> employees(@RequestParam(required = false) String department,
                                    Authentication authentication) {
        return employeeService.findAll(department, authentication.getName());
    }

    // Live search in the LDAP directory, optional ?name=ra
    @GetMapping("/api/directory/search")
    public List<Map<String, String>> search(@RequestParam(required = false) String name) {
        return directoryService.search(name);
    }

    // ---------- managers and HR admins ----------

    // Employees of the caller's own department; the department comes from the caller's LDAP entry
    @GetMapping("/api/manager/employees")
    public List<Employee> myDepartment(Authentication authentication) {
        Map<String, String> ldapEntry = directoryService.findByUid(authentication.getName());
        String department = ldapEntry == null ? null : ldapEntry.get("department");
        if (department == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "no_department_in_ldap");
        }
        return employeeService.findByDepartment(department, authentication.getName());
    }

    // ---------- HR admins only ----------

    @PostMapping("/api/hr/employees")
    public ResponseEntity<Employee> create(@RequestBody Map<String, String> body,
                                           Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(employeeService.create(body, authentication.getName()));
    }

    @GetMapping("/api/hr/access-logs")
    public List<AccessLog> accessLogs() {
        return employeeService.findAccessLogs();
    }
}
