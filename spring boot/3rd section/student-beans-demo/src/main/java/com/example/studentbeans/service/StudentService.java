package com.example.studentbeans.service;

import com.example.studentbeans.entity.Student;
import com.example.studentbeans.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

// @Service -> Spring registers this as a bean (business layer)
@Service
public class StudentService {

    private final StudentRepository studentRepository;

    // Constructor injection: Spring supplies the StudentRepository bean
    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
        System.out.println(">>> StudentService bean created, repository injected");
    }

    public Student create(Student student) {
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + student.getEmail());
        }
        return studentRepository.save(student);
    }

    public List<Student> findAll() {
        return studentRepository.findAll();
    }

    public List<Student> findByCourse(String course) {
        return studentRepository.findByCourse(course);
    }

    public Student findById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Student not found with id " + id));
    }

    public Student update(Long id, Student updated) {
        Student existing = findById(id);
        existing.setName(updated.getName());
        existing.setEmail(updated.getEmail());
        existing.setCourse(updated.getCourse());
        return studentRepository.save(existing);
    }

    public void delete(Long id) {
        studentRepository.delete(findById(id));
    }
}
