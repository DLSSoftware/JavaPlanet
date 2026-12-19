package com.example.imageupload.service;

import com.example.imageupload.entity.Student;
import com.example.imageupload.repository.StudentRepository;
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

    public Student createStudent(String name, String email, MultipartFile image) {
        Student student = new Student();
        student.setName(name);
        student.setEmail(email);
        if (image != null && !image.isEmpty()) {
            attachImage(student, image);
        }
        return studentRepository.save(student);
    }

    public Student uploadImage(Long id, MultipartFile image) {
        Student student = getStudent(id);
        attachImage(student, image);
        return studentRepository.save(student);
    }

    public Student getStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Student not found with id " + id));
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student getStudentWithImage(Long id) {
        Student student = getStudent(id);
        if (student.getImageData() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Student " + id + " has no profile image");
        }
        return student;
    }

    public void deleteImage(Long id) {
        Student student = getStudent(id);
        student.setImageName(null);
        student.setImageType(null);
        student.setImageData(null);
        studentRepository.save(student);
    }

    private void attachImage(Student student, MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Image file is required");
        }
        String contentType = image.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Only image files are allowed (png, jpg, gif...)");
        }
        try {
            student.setImageName(StringUtils.cleanPath(String.valueOf(image.getOriginalFilename())));
            student.setImageType(contentType);
            student.setImageData(image.getBytes());
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Could not read the uploaded file");
        }
    }
}
