package com.example.employeeservice.controller;

import com.example.employeeservice.entity.Employee;
import com.example.employeeservice.service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // POST /api/employees  (validates the department using RestClient)
    @PostMapping
    public ResponseEntity<Employee> createEmployee(@RequestBody Employee employee) {
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.createEmployee(employee));
    }

    // GET /api/employees
    @GetMapping
    public List<Employee> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    // GET /api/employees/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployeeById(@PathVariable Long id) {
        return employeeService.getEmployeeById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/employees/department/{departmentId}
    @GetMapping("/department/{departmentId}")
    public List<Employee> getEmployeesByDepartment(@PathVariable Long departmentId) {
        return employeeService.getEmployeesByDepartment(departmentId);
    }

    // GET /api/employees/{id}/details  (RestClient - synchronous)
    @GetMapping("/{id}/details")
    public Map<String, Object> getEmployeeWithDepartment(@PathVariable Long id) {
        return employeeService.getEmployeeWithDepartment(id);
    }

    // GET /api/employees/{id}/details-reactive  (WebClient - non-blocking)
    @GetMapping("/{id}/details-reactive")
    public Mono<Map<String, Object>> getEmployeeWithDepartmentReactive(@PathVariable Long id) {
        return employeeService.getEmployeeWithDepartmentReactive(id);
    }

    // GET /api/employees/with-departments  (WebClient - one call for all departments)
    @GetMapping("/with-departments")
    public Mono<List<Map<String, Object>>> getAllEmployeesWithDepartments() {
        return employeeService.getAllEmployeesWithDepartments();
    }
}
