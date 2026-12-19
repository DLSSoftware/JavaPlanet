package com.example.multiplefileupload.service;

import com.example.multiplefileupload.entity.Certificate;
import com.example.multiplefileupload.entity.Student;
import com.example.multiplefileupload.repository.CertificateRepository;
import com.example.multiplefileupload.repository.StudentRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final CertificateRepository certificateRepository;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Value("${file.max-files}")
    private int maxFiles;

    private Path root;

    public StudentService(StudentRepository studentRepository,
                          CertificateRepository certificateRepository) {
        this.studentRepository = studentRepository;
        this.certificateRepository = certificateRepository;
    }

    @PostConstruct
    public void init() {
        try {
            root = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new IllegalStateException("Could not create upload folder " + uploadDir, e);
        }
    }

    // ---------- Student ----------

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

    // ---------- Multiple certificates in ONE request ----------

    public List<Certificate> uploadCertificates(Long studentId, List<MultipartFile> files) {
        getStudent(studentId);

        if (files == null || files.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please select at least one file");
        }
        if (files.size() > maxFiles) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "You can upload a maximum of " + maxFiles + " files at a time");
        }

        // Step 1: validate EVERY file first, so either all are stored or none
        for (MultipartFile file : files) {
            if (file.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "File '" + file.getOriginalFilename() + "' is empty");
            }
            extensionFor(file);
        }

        // Step 2: store the files one by one
        List<Certificate> certificates = new ArrayList<>();
        List<Path> savedPaths = new ArrayList<>();
        try {
            for (MultipartFile file : files) {
                String storedName = UUID.randomUUID() + extensionFor(file);
                Path target = root.resolve(storedName).normalize();

                try (InputStream inputStream = file.getInputStream()) {
                    Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
                }
                savedPaths.add(target);

                Certificate certificate = new Certificate();
                certificate.setStudentId(studentId);
                certificate.setOriginalFileName(StringUtils.cleanPath(String.valueOf(file.getOriginalFilename())));
                certificate.setStoredFileName(storedName);
                certificate.setFileType(file.getContentType());
                certificate.setFileSize(file.getSize());
                certificates.add(certificate);
            }
        } catch (IOException e) {
            // Something failed: remove the files already written in this request
            for (Path path : savedPaths) {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                    // nothing more to do
                }
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not store the files");
        }

        // Step 3: save all file details in MySQL
        return certificateRepository.saveAll(certificates);
    }

    public List<Certificate> getCertificates(Long studentId) {
        getStudent(studentId);
        return certificateRepository.findByStudentId(studentId);
    }

    public Certificate getCertificate(Long studentId, Long certificateId) {
        Certificate certificate = certificateRepository.findById(certificateId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Certificate not found with id " + certificateId));
        if (!certificate.getStudentId().equals(studentId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Certificate " + certificateId + " does not belong to student " + studentId);
        }
        return certificate;
    }

    public Resource loadFile(Certificate certificate) {
        Path file = root.resolve(certificate.getStoredFileName()).normalize();
        if (!Files.exists(file)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "File is missing on the server");
        }
        return new FileSystemResource(file);
    }

    public void deleteCertificate(Long studentId, Long certificateId) {
        Certificate certificate = getCertificate(studentId, certificateId);
        try {
            Files.deleteIfExists(root.resolve(certificate.getStoredFileName()).normalize());
        } catch (IOException ignored) {
            // the database record is more important than a leftover file
        }
        certificateRepository.delete(certificate);
    }

    private String extensionFor(MultipartFile file) {
        String contentType = file.getContentType();
        if ("application/pdf".equals(contentType)) return ".pdf";
        if ("image/png".equals(contentType)) return ".png";
        if ("image/jpeg".equals(contentType)) return ".jpg";
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "File '" + file.getOriginalFilename() + "' is not allowed. Only PDF, PNG and JPEG files are accepted");
    }
}
