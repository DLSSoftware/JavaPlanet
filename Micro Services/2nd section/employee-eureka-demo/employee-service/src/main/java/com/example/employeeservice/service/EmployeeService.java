package com.example.employeeservice.service;

import com.example.employeeservice.entity.Employee;
import com.example.employeeservice.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final RestClient departmentClient;
    private final DiscoveryClient discoveryClient;

    public EmployeeService(EmployeeRepository employeeRepository,
                           RestClient.Builder loadBalancedRestClientBuilder,
                           DiscoveryClient discoveryClient,
                           @Value("${department.service.url}") String departmentServiceUrl) {
        this.employeeRepository = employeeRepository;
        this.discoveryClient = discoveryClient;
        // base URL uses the service NAME registered in Eureka
        this.departmentClient = loadBalancedRestClientBuilder.baseUrl(departmentServiceUrl).build();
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

    // ======================= Calls using Eureka service discovery =======================

    // Validate the department (found through Eureka), then save the employee
    public Employee createEmployee(Employee request) {
        if (request.getName() == null || request.getEmail() == null || request.getDepartmentId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "name, email and departmentId are required");
        }

        fetchDepartment(request.getDepartmentId());

        request.setId(null);
        return employeeRepository.save(request);
    }

    // Employee + department details
    public Map<String, Object> getEmployeeWithDepartment(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Employee not found with id " + id));

        Map<String, Object> department = fetchDepartment(employee.getDepartmentId());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", employee.getId());
        response.put("name", employee.getName());
        response.put("email", employee.getEmail());
        response.put("designation", employee.getDesignation());
        response.put("departmentId", employee.getDepartmentId());
        response.put("departmentName", department.get("name"));
        response.put("departmentLocation", department.get("location"));
        return response;
    }

    // Which department-service instance answered this call? (client-side load balancing)
    public Map<String, Object> getDepartmentInstanceInfo() {
        try {
            return departmentClient.get()
                    .uri("/api/departments/info")
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {
                    });
        } catch (ResourceAccessException | HttpServerErrorException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Department service is unavailable");
        }
    }

    // Everything currently registered in Eureka, using DiscoveryClient
    public Map<String, List<String>> getDiscoveredServices() {
        Map<String, List<String>> result = new LinkedHashMap<>();
        for (String serviceId : discoveryClient.getServices()) {
            List<String> instances = discoveryClient.getInstances(serviceId).stream()
                    .map(instance -> instance.getHost() + ":" + instance.getPort())
                    .toList();
            result.put(serviceId, instances);
        }
        return result;
    }

    private Map<String, Object> fetchDepartment(Long departmentId) {
        try {
            return departmentClient.get()
                    .uri("/api/departments/{id}", departmentId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {
                    });
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Department not found with id " + departmentId);
        } catch (ResourceAccessException | HttpServerErrorException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Department service is unavailable");
        }
    }
}
