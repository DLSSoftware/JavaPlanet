package com.example.singlefileupload.service;

import com.example.singlefileupload.entity.Student;
import com.example.singlefileupload.repository.StudentRepository;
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
import java.util.List;
import java.util.UUID;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    @Value("${file.upload-dir}")
    private String uploadDir;

    private Path root;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // Creates the uploads folder when the application starts
    @PostConstruct
    public void init() {
        try {
            root = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new IllegalStateException("Could not create upload folder " + uploadDir, e);
        }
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

    // Receives ONE file, stores it in the uploads folder and saves its details in MySQL
    public Student uploadProfileImage(Long id, MultipartFile file) {
        Student student = getStudent(id);

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please select an image file");
        }

        String extension = extensionFor(file.getContentType());

        // Unique name: avoids name clashes and unsafe file names such as ../../x.png
        String storedName = UUID.randomUUID() + extension;
        Path target = root.resolve(storedName).normalize();

        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not store the file");
        }

        // Replacing the image: remove the old file from the folder
        deleteFileQuietly(student.getStoredFileName());

        student.setOriginalFileName(StringUtils.cleanPath(String.valueOf(file.getOriginalFilename())));
        student.setStoredFileName(storedName);
        student.setImageType(file.getContentType());
        student.setImageSize(file.getSize());
        return studentRepository.save(student);
    }

    public Student getStudentWithImage(Long id) {
        Student student = getStudent(id);
        if (student.getStoredFileName() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student " + id + " has no profile image");
        }
        return student;
    }

    // Reads the stored file from the uploads folder
    public Resource loadImage(Student student) {
        Path file = root.resolve(student.getStoredFileName()).normalize();
        if (!Files.exists(file)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Image file is missing on the server");
        }
        return new FileSystemResource(file);
    }

    public void deleteProfileImage(Long id) {
        Student student = getStudentWithImage(id);
        deleteFileQuietly(student.getStoredFileName());
        student.setOriginalFileName(null);
        student.setStoredFileName(null);
        student.setImageType(null);
        student.setImageSize(null);
        studentRepository.save(student);
    }

    private String extensionFor(String contentType) {
        if ("image/png".equals(contentType)) return ".png";
        if ("image/jpeg".equals(contentType)) return ".jpg";
        if ("image/gif".equals(contentType)) return ".gif";
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Only PNG, JPEG and GIF images are allowed");
    }

    private void deleteFileQuietly(String storedName) {
        if (storedName == null) {
            return;
        }
        try {
            Files.deleteIfExists(root.resolve(storedName).normalize());
        } catch (IOException ignored) {
            // the database record is more important than a leftover file
        }
    }
}
