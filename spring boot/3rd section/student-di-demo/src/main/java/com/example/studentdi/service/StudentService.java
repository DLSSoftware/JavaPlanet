package com.example.studentdi.service;

import com.example.studentdi.entity.Student;
import com.example.studentdi.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final NotificationService notificationService;

    // Constructor injection of TWO dependencies.
    // NotificationService has 2 beans; Spring picks the @Primary one (Email).
    public StudentService(StudentRepository studentRepository,
                          NotificationService notificationService) {
        this.studentRepository = studentRepository;
        this.notificationService = notificationService;
        System.out.println(">>> StudentService created with: "
                + notificationService.getClass().getSimpleName());
    }

    public Student create(Student student) {
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + student.getEmail());
        }
        Student saved = studentRepository.save(student);
        notificationService.notifyStudent(saved.getEmail(), "Welcome " + saved.getName() + "!");
        return saved;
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
