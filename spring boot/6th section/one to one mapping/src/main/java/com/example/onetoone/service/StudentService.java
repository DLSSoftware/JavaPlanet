package com.example.onetoone.service;

import com.example.onetoone.entity.Student;
import com.example.onetoone.entity.StudentProfile;
import com.example.onetoone.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    // The student JSON may contain a "profile": both rows are saved (cascade)
    public Optional<Student> create(Student student) {
        if (repository.existsByEmail(student.getEmail())) {
            return Optional.empty();
        }
        student.setId(null);
        return Optional.of(repository.save(student));
    }

    public List<Student> findAll() {
        return repository.findAll();
    }

    public Optional<Student> findById(Long id) {
        return repository.findById(id);
    }

    public List<Student> findByCity(String city) {
        return repository.findByProfileCity(city);
    }

    // Adds a profile to a student, or REPLACES the existing one (the old row is deleted by orphanRemoval)
    @Transactional
    public Optional<Student> saveProfile(Long studentId, StudentProfile profile) {
        return repository.findById(studentId).map(student -> {
            profile.setId(null);
            student.setProfile(profile);
            return repository.save(student);
        });
    }

    // Removes only the profile, the student stays
    @Transactional
    public boolean removeProfile(Long studentId) {
        Optional<Student> student = repository.findById(studentId);
        if (student.isEmpty() || student.get().getProfile() == null) {
            return false;
        }
        student.get().setProfile(null);       // orphanRemoval deletes the profile row
        return true;
    }

    // Deletes the student AND its profile (cascade)
    public boolean delete(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }
}
