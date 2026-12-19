package net.codejava.employeeapp.controller;

import net.codejava.employeeapp.entity.Employee;
import net.codejava.employeeapp.repository.EmployeeRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeRepository repository;

    public EmployeeController(EmployeeRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public Employee addEmployee(
            @RequestBody Employee employee) {

        return repository.save(employee);
    }

    @GetMapping
    public List<Employee> getEmployees() {

        return repository.findAll();
    }
}