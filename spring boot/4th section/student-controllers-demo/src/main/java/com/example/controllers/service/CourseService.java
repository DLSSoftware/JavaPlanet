package com.example.controllers.service;

import com.example.controllers.entity.Course;
import com.example.controllers.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CourseService {

    private final CourseRepository repository;

    public CourseService(CourseRepository repository) {
        this.repository = repository;
    }

    public Course save(Course course) {
        return repository.save(course);
    }

    public List<Course> findAll(String title) {
        return (title == null) ? repository.findAll() : repository.findByTitleContainingIgnoreCase(title);
    }

    public Optional<Course> findById(Long id) {
        return repository.findById(id);
    }

    public boolean delete(Long id) {
        if (!repository.existsById(id)) return false;
        repository.deleteById(id);
        return true;
    }
}
