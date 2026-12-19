package com.example.employeeservice.service;

import com.example.employeeservice.entity.Employee;
import com.example.employeeservice.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final RestClient departmentRestClient;   // synchronous (blocking) client
    private final WebClient departmentWebClient;     // reactive (non-blocking) client

    public EmployeeService(EmployeeRepository employeeRepository,
                           @Value("${department.service.url}") String departmentServiceUrl) {
        this.employeeRepository = employeeRepository;
        this.departmentRestClient = RestClient.builder().baseUrl(departmentServiceUrl).build();
        this.departmentWebClient = WebClient.builder().baseUrl(departmentServiceUrl).build();
    }

    // ======================= Local operations =======================

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Optional<Employee> getEmployeeById(Long id) {
        return employeeRepository.findById(id);
    }

    public List<Employee> getEmployeesByDepartment(Long departmentId) {
        return employeeRepository.findByDepartmentId(departmentId);
    }

    // ======================= RestClient (synchronous) =======================

    // Validate the department through the department service, then save the employee
    public Employee createEmployee(Employee request) {
        if (request.getName() == null || request.getEmail() == null || request.getDepartmentId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "name, email and departmentId are required");
        }

        fetchDepartment(request.getDepartmentId());   // throws 400 / 503 if the department is not usable

        request.setId(null);
        return employeeRepository.save(request);
    }

    // Employee + department details using RestClient
    public Map<String, Object> getEmployeeWithDepartment(Long id) {
        Employee employee = findEmployee(id);
        Map<String, Object> department = fetchDepartment(employee.getDepartmentId());
        return toResponse(employee, department);
    }

    private Map<String, Object> fetchDepartment(Long departmentId) {
        try {
            return departmentRestClient.get()
                    .uri("/api/departments/{id}", departmentId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {
                    });
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Department not found with id " + departmentId);
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Department service is unavailable");
        }
    }

    // ======================= WebClient (non-blocking) =======================

    // Employee + department details using WebClient (returns a Mono)
    public Mono<Map<String, Object>> getEmployeeWithDepartmentReactive(Long id) {
        Employee employee = findEmployee(id);

        return departmentWebClient.get()
                .uri("/api/departments/{id}", employee.getDepartmentId())
                .retrieve()
                .onStatus(status -> status.value() == 404, response -> Mono.error(
                        new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                "Department not found with id " + employee.getDepartmentId())))
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {
                })
                .map(department -> toResponse(employee, department))
                .onErrorMap(WebClientRequestException.class,
                        e -> new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                                "Department service is unavailable"));
    }

    // All employees with their department names: ONE call to the department service, joined in memory
    public Mono<List<Map<String, Object>>> getAllEmployeesWithDepartments() {
        List<Employee> employees = employeeRepository.findAll();

        return departmentWebClient.get()
                .uri("/api/departments")
                .retrieve()
                .bodyToFlux(new ParameterizedTypeReference<Map<String, Object>>() {
                })
                .collectMap(department -> Long.valueOf(String.valueOf(department.get("id"))))
                .map(departments -> employees.stream()
                        .map(employee -> toResponse(employee, departments.get(employee.getDepartmentId())))
                        .toList())
                .onErrorMap(WebClientRequestException.class,
                        e -> new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                                "Department service is unavailable"));
    }

    // ======================= Helpers =======================

    private Employee findEmployee(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Employee not found with id " + id));
    }

    private Map<String, Object> toResponse(Employee employee, Map<String, Object> department) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", employee.getId());
        response.put("name", employee.getName());
        response.put("email", employee.getEmail());
        response.put("designation", employee.getDesignation());
        response.put("departmentId", employee.getDepartmentId());
        response.put("departmentName", department == null ? null : department.get("name"));
        response.put("departmentLocation", department == null ? null : department.get("location"));
        return response;
    }
}
