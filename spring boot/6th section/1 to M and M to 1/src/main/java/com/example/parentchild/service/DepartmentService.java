package com.example.parentchild.service;

import com.example.parentchild.entity.Department;
import com.example.parentchild.entity.Student;
import com.example.parentchild.repository.DepartmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class DepartmentService {

    private final DepartmentRepository repository;

    public DepartmentService(DepartmentRepository repository) {
        this.repository = repository;
    }

    // Saving a parent also saves its children (cascade)
    public Optional<Department> create(Department department) {
        if (repository.existsByNameIgnoreCase(department.getName())) {
            return Optional.empty();
        }
        department.setId(null);
        return Optional.of(repository.save(department));
    }

    // 1 query: parents and children together
    public List<Department> findAllWithStudents() {
        return repository.findAllWithStudents();
    }

    // 1 query for parents, then 1 more query PER parent when the children are read (N+1)
    public List<Department> findAllLazy() {
        return repository.findAll();
    }

    public Optional<Department> findById(Long id) {
        return repository.findById(id);
    }

    public List<Department> findByStudentName(String name) {
        return repository.findDistinctByStudentsNameContainingIgnoreCase(name);
    }

    public Optional<Department> rename(Long id, String newName) {
        return repository.findById(id).map(department -> {
            department.setName(newName);
            return repository.save(department);
        });
    }

    // Removes ONE child from the parent's list; orphanRemoval deletes that student row
    @Transactional
    public boolean removeStudent(Long departmentId, Long studentId) {
        Optional<Department> department = repository.findById(departmentId);
        if (department.isEmpty()) {
            return false;
        }
        Optional<Student> child = department.get().getStudents().stream()
                .filter(s -> s.getId().equals(studentId))
                .findFirst();
        if (child.isEmpty()) {
            return false;
        }
        department.get().removeStudent(child.get());
        return true;
    }

    // Deleting the parent also deletes all its children (cascade)
    public boolean delete(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }
}
