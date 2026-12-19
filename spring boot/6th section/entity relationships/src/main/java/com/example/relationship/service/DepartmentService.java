package com.example.relationship.service;

import com.example.relationship.entity.Department;
import com.example.relationship.repository.DepartmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DepartmentService {

    private final DepartmentRepository repository;

    public DepartmentService(DepartmentRepository repository) {
        this.repository = repository;
    }

    // Saving a department also saves the students inside it (cascade)
    public Optional<Department> create(Department department) {
        if (repository.existsByNameIgnoreCase(department.getName())) {
            return Optional.empty();
        }
        department.setId(null);
        return Optional.of(repository.save(department));
    }

    public List<Department> findAll() {
        return repository.findAll();
    }

    public Optional<Department> findById(Long id) {
        return repository.findById(id);
    }

    public Optional<Department> rename(Long id, String newName) {
        return repository.findById(id).map(department -> {
            department.setName(newName);
            return repository.save(department);
        });
    }

    // Deleting a department also deletes its students (cascade)
    public boolean delete(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }
}
