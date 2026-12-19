package com.example.examportal.service;

import com.example.examportal.entity.Exam;
import com.example.examportal.repository.ExamRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ExamService {

    private final ExamRepository examRepository;

    public ExamService(ExamRepository examRepository) {
        this.examRepository = examRepository;
    }

    public List<Exam> getAll() {
        return examRepository.findAll();
    }

    public Optional<Exam> findById(Long id) {
        return examRepository.findById(id);
    }

    public Exam create(Exam exam, String createdBy) {
        validate(exam);
        exam.setId(null);
        exam.setCreatedBy(createdBy);
        return examRepository.save(exam);
    }

    public Optional<Exam> update(Long id, Exam updated) {
        validate(updated);
        return examRepository.findById(id).map(existing -> {
            existing.setTitle(updated.getTitle());
            existing.setSubject(updated.getSubject());
            existing.setDurationMinutes(updated.getDurationMinutes());
            existing.setTotalMarks(updated.getTotalMarks());
            return examRepository.save(existing);
        });
    }

    // METHOD-LEVEL SECURITY: even though the URL rule only asks for a login,
    // this method itself can be executed by an ADMIN only.
    @PreAuthorize("hasRole('ADMIN')")
    public boolean delete(Long id) {
        if (!examRepository.existsById(id)) {
            return false;
        }
        examRepository.deleteById(id);
        return true;
    }

    private void validate(Exam exam) {
        if (exam.getTitle() == null || exam.getTitle().trim().isEmpty()
                || exam.getSubject() == null || exam.getSubject().trim().isEmpty()) {
            throw new IllegalArgumentException("title and subject are required");
        }
        if (exam.getDurationMinutes() == null || exam.getDurationMinutes() <= 0
                || exam.getTotalMarks() == null || exam.getTotalMarks() <= 0) {
            throw new IllegalArgumentException("durationMinutes and totalMarks must be greater than 0");
        }
    }
}
