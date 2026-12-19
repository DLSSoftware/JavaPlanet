package com.example.certificate.service;

import com.example.certificate.entity.Student;
import com.example.certificate.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student createStudent(Student student) {
        student.setId(null);
        return studentRepository.save(student);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student getStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Student not found with id " + id));
    }

    // Stores the certificate (PDF) so that it can be downloaded later
    public Student saveCertificate(Long id, MultipartFile file) {
        Student student = getStudent(id);
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Certificate file is required");
        }
        if (!"application/pdf".equals(file.getContentType())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only PDF certificates are allowed");
        }
        try {
            student.setCertificateName(StringUtils.cleanPath(String.valueOf(file.getOriginalFilename())));
            student.setCertificateType(file.getContentType());
            student.setCertificateData(file.getBytes());
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not read the uploaded file");
        }
        return studentRepository.save(student);
    }

    // Returns the student only if a certificate exists, otherwise 404
    public Student getStudentWithCertificate(Long id) {
        Student student = getStudent(id);
        if (student.getCertificateData() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No certificate found for student " + id);
        }
        return student;
    }
}
