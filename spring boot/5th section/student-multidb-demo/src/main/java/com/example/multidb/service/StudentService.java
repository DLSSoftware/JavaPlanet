package com.example.multidb.service;

import com.example.multidb.model.Student;
import com.example.multidb.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public Student create(Student student) {
        return repository.save(student);
    }

    public List<Student> findAll() {
        return repository.findAll();
    }

    public Optional<Student> findById(Long id) {
        return repository.findById(id);
    }

    public Optional<Student> update(Long id, Student student) {
        if (repository.update(id, student) == 0) {
            return Optional.empty();
        }
        return repository.findById(id);
    }

    public boolean delete(Long id) {
        return repository.deleteById(id) > 0;
    }

    public String databaseName() {
        return repository.databaseName();
    }
}
