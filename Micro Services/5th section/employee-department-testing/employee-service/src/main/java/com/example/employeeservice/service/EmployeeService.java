package com.example.employeeservice.service;

import com.example.employeeservice.entity.Employee;
import com.example.employeeservice.repository.EmployeeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentClient departmentClient;

    public EmployeeService(EmployeeRepository employeeRepository, DepartmentClient departmentClient) {
        this.employeeRepository = employeeRepository;
        this.departmentClient = departmentClient;
    }

    public Employee createEmployee(Employee request) {
        if (isBlank(request.getName()) || isBlank(request.getEmail()) || request.getDepartmentId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name, email and departmentId are required");
        }
        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Employee email already exists");
        }
        if (!departmentClient.departmentExists(request.getDepartmentId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Department not found: " + request.getDepartmentId());
        }
        return employeeRepository.save(new Employee(
                request.getName(), request.getEmail(), request.getPosition(), request.getDepartmentId()));
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found: " + id));
    }

    public List<Employee> getEmployeesByDepartment(Long departmentId) {
        return employeeRepository.findByDepartmentId(departmentId);
    }

    public Employee updateEmployee(Long id, Employee request) {
        Employee existing = getEmployeeById(id);
        if (request.getDepartmentId() != null && !request.getDepartmentId().equals(existing.getDepartmentId())) {
            if (!departmentClient.departmentExists(request.getDepartmentId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Department not found: " + request.getDepartmentId());
            }
            existing.setDepartmentId(request.getDepartmentId());
        }
        if (!isBlank(request.getName())) {
            existing.setName(request.getName());
        }
        if (request.getPosition() != null) {
            existing.setPosition(request.getPosition());
        }
        return employeeRepository.save(existing);
    }

    public void deleteEmployee(Long id) {
        Employee existing = getEmployeeById(id);
        employeeRepository.delete(existing);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
