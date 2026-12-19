package com.example.rowmapping.service;

import com.example.rowmapping.model.Student;
import com.example.rowmapping.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public void create(Student student) {
        repository.save(student);
    }

    public List<Student> findAll() {
        return repository.findAll();
    }

    public Optional<Student> findById(Long id) {
        return repository.findById(id);
    }

    public List<Student> findAllAuto() {
        return repository.findAllAuto();
    }

    public List<String> findAllNames() {
        return repository.findAllNames();
    }

    public Map<String, List<Student>> groupByDepartment() {
        return repository.groupByDepartment();
    }
}
