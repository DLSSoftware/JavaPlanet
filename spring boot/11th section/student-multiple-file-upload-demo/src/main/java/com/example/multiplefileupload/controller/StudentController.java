package com.example.multiplefileupload.controller;

import com.example.multiplefileupload.entity.Certificate;
import com.example.multiplefileupload.entity.Student;
import com.example.multiplefileupload.service.StudentService;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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

    // 2. Upload SEVERAL certificates in one request (form-data, same key "files" repeated)
    @PostMapping(value = "/{studentId}/certificates", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<List<Certificate>> uploadCertificates(
            @PathVariable Long studentId,
            @RequestParam("files") List<MultipartFile> files) {
        List<Certificate> saved = studentService.uploadCertificates(studentId, files);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // 3. List the certificates of a student
    @GetMapping("/{studentId}/certificates")
    public List<Certificate> getCertificates(@PathVariable Long studentId) {
        return studentService.getCertificates(studentId);
    }

    // 4. Download one certificate
    @GetMapping("/{studentId}/certificates/{certificateId}")
    public ResponseEntity<Resource> downloadCertificate(@PathVariable Long studentId,
                                                        @PathVariable Long certificateId) {
        Certificate certificate = studentService.getCertificate(studentId, certificateId);
        Resource file = studentService.loadFile(certificate);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(certificate.getFileType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(certificate.getOriginalFileName()).build().toString())
                .body(file);
    }

    // 5. Delete one certificate (file + database row)
    @DeleteMapping("/{studentId}/certificates/{certificateId}")
    public ResponseEntity<String> deleteCertificate(@PathVariable Long studentId,
                                                    @PathVariable Long certificateId) {
        studentService.deleteCertificate(studentId, certificateId);
        return ResponseEntity.ok("Certificate " + certificateId + " deleted");
    }

    @GetMapping("/{id}")
    public Student getStudent(@PathVariable Long id) {
        return studentService.getStudent(id);
    }

    @GetMapping
    public List<Student> getAllStudents() {
        return studentService.getAllStudents();
    }
}
