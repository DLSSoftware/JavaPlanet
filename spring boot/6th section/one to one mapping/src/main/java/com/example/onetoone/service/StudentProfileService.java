package com.example.onetoone.service;

import com.example.onetoone.entity.StudentProfile;
import com.example.onetoone.repository.StudentProfileRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StudentProfileService {

    private final StudentProfileRepository repository;

    public StudentProfileService(StudentProfileRepository repository) {
        this.repository = repository;
    }

    public List<StudentProfile> findAll() {
        return repository.findAll();
    }

    public Optional<StudentProfile> findById(Long id) {
        return repository.findById(id);
    }
}
