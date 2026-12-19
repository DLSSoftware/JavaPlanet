package com.example.globalexception.service;

import com.example.globalexception.entity.Student;
import com.example.globalexception.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student createStudent(Student student) {
        validate(student);
        studentRepository.findByEmail(student.getEmail()).ifPresent(existing -> {
            throw new DuplicateStudentException(student.getEmail());
        });
        student.setId(null);
        return studentRepository.save(student);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }

    public Student updateStudent(Long id, Student updated) {
        Student existing = getStudentById(id);
        validate(updated);
        studentRepository.findByEmail(updated.getEmail()).ifPresent(other -> {
            if (!other.getId().equals(id)) {
                throw new DuplicateStudentException(updated.getEmail());
            }
        });
        existing.setName(updated.getName());
        existing.setEmail(updated.getEmail());
        existing.setAge(updated.getAge());
        return studentRepository.save(existing);
    }

    public void deleteStudent(Long id) {
        studentRepository.delete(getStudentById(id));
    }

    private void validate(Student student) {
        if (student.getName() == null || student.getName().isBlank()) {
            throw new InvalidDataException("Student name is required");
        }
        if (student.getEmail() == null || !student.getEmail().contains("@")) {
            throw new InvalidDataException("A valid email is required");
        }
        if (student.getAge() == null || student.getAge() < 15 || student.getAge() > 60) {
            throw new InvalidDataException("Age must be between 15 and 60");
        }
    }
}
