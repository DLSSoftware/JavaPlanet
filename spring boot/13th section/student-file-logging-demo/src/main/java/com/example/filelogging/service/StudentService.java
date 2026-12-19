package com.example.filelogging.service;

import com.example.filelogging.entity.Student;
import com.example.filelogging.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Service
public class StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentService.class);

    private final StudentRepository studentRepository;

    // Same property Spring Boot uses to create the log file
    @Value("${logging.file.name}")
    private String logFileName;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student create(Student student) {
        log.info("Creating student with email={}", student.getEmail());
        if (studentRepository.existsByEmail(student.getEmail())) {
            log.warn("Create rejected - email already exists: {}", student.getEmail());
            throw new IllegalArgumentException("Email already registered: " + student.getEmail());
        }
        try {
            Student saved = studentRepository.save(student);
            log.info("Student created successfully with id={}", saved.getId());
            return saved;
        } catch (Exception ex) {
            log.error("Failed to create student with email={}", student.getEmail(), ex);
            throw ex;
        }
    }

    public List<Student> getAll() {
        log.info("Fetching all students");
        List<Student> students = studentRepository.findAll();
        log.debug("Total students found: {}", students.size());
        return students;
    }

    public Student getById(Long id) {
        log.info("Fetching student with id={}", id);
        return studentRepository.findById(id).orElseThrow(() -> {
            log.warn("Student not found with id={}", id);
            return new IllegalArgumentException("Student not found: " + id);
        });
    }

    public Student update(Long id, Student updated) {
        log.info("Updating student with id={}", id);
        Student existing = getById(id);
        existing.setName(updated.getName());
        existing.setEmail(updated.getEmail());
        existing.setCourse(updated.getCourse());
        Student saved = studentRepository.save(existing);
        log.info("Student updated successfully with id={}", saved.getId());
        return saved;
    }

    public void delete(Long id) {
        log.info("Deleting student with id={}", id);
        if (!studentRepository.existsById(id)) {
            log.warn("Delete failed - student not found with id={}", id);
            throw new IllegalArgumentException("Student not found: " + id);
        }
        studentRepository.deleteById(id);
        log.info("Student deleted successfully with id={}", id);
    }

    // Writes many lines quickly so the 10KB limit is crossed and the file rolls over
    public int generateLogs(int count) {
        log.info("Generating {} sample log lines", count);
        for (int i = 1; i <= count; i++) {
            log.info("Sample log line {} - Student processing batch in progress", i);
        }
        log.warn("Sample WARN line written after {} lines", count);
        return count;
    }

    // Reads the last N lines of the current log file (demo only - do not expose logs like this in production)
    public List<String> tailLog(int lines) throws IOException {
        Path path = Paths.get(logFileName);
        if (!Files.exists(path)) {
            log.warn("Log file not found at {}", path.toAbsolutePath());
            throw new IllegalArgumentException("Log file not found: " + path.toAbsolutePath());
        }
        List<String> all = Files.readAllLines(path, StandardCharsets.UTF_8);
        int from = Math.max(0, all.size() - lines);
        return new ArrayList<>(all.subList(from, all.size()));
    }

    // Lists the current file and the rolled-over archive files with their sizes
    public List<String> listLogFiles() throws IOException {
        List<String> result = new ArrayList<>();
        Path current = Paths.get(logFileName);
        if (Files.exists(current)) {
            result.add(current + "  (" + Files.size(current) + " bytes)");
        }
        Path archive = current.toAbsolutePath().getParent().resolve("archive");
        if (Files.exists(archive)) {
            try (Stream<Path> files = Files.list(archive)) {
                for (Path p : (Iterable<Path>) files.sorted()::iterator) {
                    result.add("archive/" + p.getFileName() + "  (" + Files.size(p) + " bytes)");
                }
            }
        }
        return result;
    }
}
