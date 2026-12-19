package com.example.ldapdirectory.service;

import com.example.ldapdirectory.entity.AccessLog;
import com.example.ldapdirectory.entity.Employee;
import com.example.ldapdirectory.repository.AccessLogRepository;
import com.example.ldapdirectory.repository.EmployeeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final AccessLogRepository accessLogRepository;

    public EmployeeService(EmployeeRepository employeeRepository, AccessLogRepository accessLogRepository) {
        this.employeeRepository = employeeRepository;
        this.accessLogRepository = accessLogRepository;
    }

    // Profiles of the four LDAP users
    public void seedEmployees() {
        if (employeeRepository.count() > 0) {
            return;
        }
        add("rahul", "Rahul Sharma", "rahul.sharma@company.com", "Engineering", "Software Engineer", "+91-9000000001", "Hyderabad");
        add("priya", "Priya Nair", "priya.nair@company.com", "Engineering", "Engineering Manager", "+91-9000000002", "Hyderabad");
        add("anita", "Anita Desai", "anita.desai@company.com", "Human Resources", "HR Manager", "+91-9000000003", "Bengaluru");
        add("vikram", "Vikram Singh", "vikram.singh@company.com", "Finance", "Accountant", "+91-9000000004", "Chennai");
    }

    private void add(String empId, String fullName, String email, String department,
                     String designation, String phone, String location) {
        Employee employee = new Employee();
        employee.setEmpId(empId);
        employee.setFullName(fullName);
        employee.setEmail(email);
        employee.setDepartment(department);
        employee.setDesignation(designation);
        employee.setPhoneNumber(phone);
        employee.setLocation(location);
        employeeRepository.save(employee);
    }

    public void log(String username, String action) {
        AccessLog entry = new AccessLog();
        entry.setUsername(username);
        entry.setAction(action);
        entry.setAccessedAt(LocalDateTime.now());
        accessLogRepository.save(entry);
    }

    public Employee findByEmpId(String empId) {
        return employeeRepository.findByEmpId(empId).orElse(null);
    }

    public List<Employee> findAll(String department, String requestedBy) {
        log(requestedBy, "LIST_EMPLOYEES");
        if (department == null || department.isBlank()) {
            return employeeRepository.findAll();
        }
        return employeeRepository.findByDepartment(department.trim());
    }

    public List<Employee> findByDepartment(String department, String requestedBy) {
        log(requestedBy, "LIST_DEPARTMENT_" + department);
        return employeeRepository.findByDepartment(department);
    }

    public Employee create(Map<String, String> body, String createdBy) {
        String empId = body.get("empId");
        String fullName = body.get("fullName");
        if (empId == null || empId.isBlank() || fullName == null || fullName.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "empId and fullName are required");
        }
        if (employeeRepository.findByEmpId(empId.trim()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "employee_already_exists");
        }
        Employee employee = new Employee();
        employee.setEmpId(empId.trim());
        employee.setFullName(fullName.trim());
        employee.setEmail(body.get("email"));
        employee.setDepartment(body.get("department"));
        employee.setDesignation(body.get("designation"));
        employee.setPhoneNumber(body.get("phoneNumber"));
        employee.setLocation(body.get("location"));
        Employee saved = employeeRepository.save(employee);
        log(createdBy, "CREATE_EMPLOYEE_" + saved.getEmpId());
        return saved;
    }

    public List<AccessLog> findAccessLogs() {
        return accessLogRepository.findAllByOrderByAccessedAtDesc();
    }
}
