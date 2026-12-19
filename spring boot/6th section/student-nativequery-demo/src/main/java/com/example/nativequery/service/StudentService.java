package com.example.nativequery.service;

import com.example.nativequery.dto.StudentPerformanceDto;
import com.example.nativequery.entity.Student;
import com.example.nativequery.projection.StudentPerformance;
import com.example.nativequery.repository.StudentReportRepository;
import com.example.nativequery.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

// Business logic lives here. The controller handles HTTP, the repository handles SQL.
@Service
public class StudentService {

    private final StudentRepository repository;
    private final StudentReportRepository reportRepository;   // class-based repository

    public StudentService(StudentRepository repository, StudentReportRepository reportRepository) {
        this.repository = repository;
        this.reportRepository = reportRepository;
    }

    // Business rule: an email can be registered only once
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

    // TYPE 1: native query returning entities
    public List<Student> findTopStudents(String department, int minMarks) {
        return repository.findTopStudents(department, minMarks);
    }

    public List<Student> findTopN(int limit) {
        return repository.findTopN(limit);
    }

    // TYPE 2: native query with projection (the performance report)
    public List<StudentPerformance> performanceReport() {
        return repository.performanceReport();
    }

    public List<StudentPerformance> performanceReport(String department) {
        return repository.performanceReportByDepartment(department);
    }

    // Same report, built with classes: StudentReportRepository + StudentPerformanceDto
    public List<StudentPerformanceDto> performanceReportWithClasses() {
        return reportRepository.findPerformanceReport();
    }

    // TYPE 3: single value. SQL returns NULL when the table is empty, so we turn that into 0.0
    public double passPercentage(int passMarks) {
        Double percentage = repository.passPercentage(passMarks);
        return percentage == null ? 0.0 : percentage;
    }

    // TYPE 4: native update
    public int addBonus(String department, int bonus) {
        return repository.addBonus(department, bonus);
    }
}
