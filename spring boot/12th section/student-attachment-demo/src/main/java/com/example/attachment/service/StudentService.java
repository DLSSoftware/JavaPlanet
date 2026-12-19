package com.example.attachment.service;

import com.example.attachment.entity.Student;
import com.example.attachment.repository.StudentRepository;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromAddress;

    public StudentService(StudentRepository studentRepository, JavaMailSender mailSender) {
        this.studentRepository = studentRepository;
        this.mailSender = mailSender;
    }

    public Student add(Student student) {
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new IllegalArgumentException("Email already registered: " + student.getEmail());
        }
        return studentRepository.save(student);
    }

    public List<Student> getAll() {
        return studentRepository.findAll();
    }

    // 1. Generate the report in memory (CSV) - no file is saved on disk
    public byte[] generateReport() {
        StringBuilder csv = new StringBuilder();
        csv.append("ID,Name,Email,Course,Department,Marks\n");
        for (Student s : studentRepository.findAll()) {
            csv.append(s.getId()).append(',')
               .append(clean(s.getName())).append(',')
               .append(clean(s.getEmail())).append(',')
               .append(clean(s.getCourse())).append(',')
               .append(clean(s.getDepartment())).append(',')
               .append(s.getMarks() == null ? "" : s.getMarks())
               .append('\n');
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    // 2. Attach the report to the email and send it
    public int sendReport(String toEmail) throws Exception {
        byte[] report = generateReport();
        int count = (int) studentRepository.count();

        MimeMessage mimeMessage = mailSender.createMimeMessage();
        // true = multipart mode, required for attachments
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

        helper.setFrom(fromAddress);
        helper.setTo(toEmail);
        helper.setSubject("Student Report - " + LocalDate.now());
        helper.setText("Hello,\n\nPlease find the attached student report containing "
                + count + " student(s).\n\nRegards,\nAdmissions Office");

        helper.addAttachment("student-report-" + LocalDate.now() + ".csv",
                new ByteArrayResource(report), "text/csv");

        mailSender.send(mimeMessage);
        return count;
    }

    // Avoid commas breaking the CSV columns
    private String clean(String value) {
        return value == null ? "" : value.replace(",", " ");
    }
}
