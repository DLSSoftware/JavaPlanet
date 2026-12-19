package com.example.certificate.controller;

import com.example.certificate.entity.Student;
import com.example.certificate.service.StudentService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // 1. Create a student (JSON)
    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.createStudent(student));
    }

    // 2. Store a certificate for the student (multipart/form-data)
    @PostMapping(value = "/{id}/certificate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Student uploadCertificate(@PathVariable Long id,
                                     @RequestParam("file") MultipartFile file) {
        return studentService.saveCertificate(id, file);
    }

    // 3. Download the certificate (browser saves the file)
    @GetMapping("/{id}/certificate/download")
    public ResponseEntity<Resource> downloadCertificate(@PathVariable Long id) {
        return buildFileResponse(id, ContentDisposition.attachment());
    }

    // 4. View the certificate in the browser (opens in the PDF viewer)
    @GetMapping("/{id}/certificate/view")
    public ResponseEntity<Resource> viewCertificate(@PathVariable Long id) {
        return buildFileResponse(id, ContentDisposition.inline());
    }

    @GetMapping("/{id}")
    public Student getStudent(@PathVariable Long id) {
        return studentService.getStudent(id);
    }

    @GetMapping
    public List<Student> getAllStudents() {
        return studentService.getAllStudents();
    }

    private ResponseEntity<Resource> buildFileResponse(Long id, ContentDisposition.Builder disposition) {
        Student student = studentService.getStudentWithCertificate(id);
        ByteArrayResource resource = new ByteArrayResource(student.getCertificateData());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(student.getCertificateType()))
                .contentLength(student.getCertificateData().length)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        disposition.filename(student.getCertificateName()).build().toString())
                .body(resource);
    }
}
