package com.example.loglevels.service;

import com.example.loglevels.entity.Student;
import com.example.loglevels.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentService.class);

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // ------------------------------------------------------------------
    // Register a student - shows TRACE, DEBUG, INFO, WARN, ERROR
    // ------------------------------------------------------------------
    public Student register(Student student) {
        log.trace("Entering register() with payload: {}", student.getEmail());          // TRACE: method flow

        log.debug("Validating registration data: name={}, age={}", student.getName(), student.getAge()); // DEBUG: developer detail

        if (student.getAge() == null || student.getAge() < 16) {
            log.warn("Registration rejected - invalid age {} for email={}", student.getAge(), student.getEmail()); // WARN: bad input, app continues
            throw new IllegalArgumentException("Student must be at least 16 years old");
        }

        if (studentRepository.existsByEmail(student.getEmail())) {
            log.warn("Registration rejected - duplicate email={}", student.getEmail());  // WARN
            throw new IllegalArgumentException("Email already registered: " + student.getEmail());
        }

        try {
            student.setStatus("REGISTERED");
            Student saved = studentRepository.save(student);
            log.info("Student registered: id={}, course={}", saved.getId(), saved.getCourse()); // INFO: business event
            log.trace("Leaving register() normally");
            return saved;
        } catch (Exception ex) {
            log.error("Database failure while registering email={}", student.getEmail(), ex); // ERROR: operation failed, stack trace
            throw ex;
        }
    }

    // ------------------------------------------------------------------
    // Process results - pass / fail / distinction / bad data
    // ------------------------------------------------------------------
    public Student processResult(Long id) {
        log.debug("Processing result for student id={}", id);

        Student student = studentRepository.findById(id).orElseThrow(() -> {
            log.warn("Result processing skipped - student not found: id={}", id);
            return new IllegalArgumentException("Student not found: " + id);
        });

        Integer marks = student.getMarks();
        if (marks == null) {
            // Data that should exist is missing - a real problem the team must look at
            log.error("Data problem: marks are missing for student id={} ({})", id, student.getEmail());
            throw new IllegalStateException("Marks not available for student " + id);
        }

        log.debug("Evaluating marks={} for student id={}", marks, id);

        if (marks >= 75) {
            student.setStatus("DISTINCTION");
            log.info("Student id={} passed with DISTINCTION (marks={})", id, marks);
        } else if (marks >= 40) {
            student.setStatus("PASSED");
            log.info("Student id={} PASSED (marks={})", id, marks);
        } else {
            student.setStatus("FAILED");
            log.warn("Student id={} FAILED (marks={}) - needs follow-up", id, marks);
        }
        return studentRepository.save(student);
    }

    public Student updateMarks(Long id, Integer marks) {
        log.debug("Updating marks for student id={} to {}", id, marks);
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Marks update skipped - student not found: id={}", id);
                    return new IllegalArgumentException("Student not found: " + id);
                });
        student.setMarks(marks);
        Student saved = studentRepository.save(student);
        log.info("Marks updated for student id={}", id);
        return saved;
    }

    public List<Student> getAll() {
        log.debug("Fetching all students");
        return studentRepository.findAll();
    }

    // Prints one message at every level so the effect of the configured level is visible
    public void logAllLevels() {
        log.trace("TRACE message - most detailed, method flow");
        log.debug("DEBUG message - developer troubleshooting detail");
        log.info("INFO message - normal business event");
        log.warn("WARN message - unexpected but recoverable");
        log.error("ERROR message - operation failed");
    }
}
