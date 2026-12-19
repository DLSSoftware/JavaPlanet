package com.example.htmlemail.service;

import com.example.htmlemail.entity.Student;
import com.example.htmlemail.repository.StudentRepository;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromAddress;

    @Value("${app.college.name}")
    private String collegeName;

    public StudentService(StudentRepository studentRepository, JavaMailSender mailSender) {
        this.studentRepository = studentRepository;
        this.mailSender = mailSender;
    }

    public Student admit(Student student) {
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new IllegalArgumentException("Email already registered: " + student.getEmail());
        }

        student.setAdmissionDate(LocalDate.now());
        student.setEmailStatus("PENDING");
        Student saved = studentRepository.save(student);

        // Admission number needs the generated id
        saved.setAdmissionNumber("ADM-" + LocalDate.now().getYear() + "-" + String.format("%04d", saved.getId()));

        // Admission succeeds even if the mail server is down
        try {
            sendAdmissionEmail(saved);
            saved.setEmailStatus("SENT");
        } catch (Exception ex) {
            System.err.println("Mail failed: " + ex.getMessage());
            saved.setEmailStatus("FAILED");
        }
        return studentRepository.save(saved);
    }

    public Student resendAdmissionEmail(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + id));
        try {
            sendAdmissionEmail(student);
            student.setEmailStatus("SENT");
        } catch (Exception ex) {
            System.err.println("Mail failed: " + ex.getMessage());
            student.setEmailStatus("FAILED");
        }
        return studentRepository.save(student);
    }

    public List<Student> getAll() {
        return studentRepository.findAll();
    }

    // MimeMessage + MimeMessageHelper(true) tells the mail client the body is HTML
    private void sendAdmissionEmail(Student student) throws Exception {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

        helper.setFrom(fromAddress);
        helper.setTo(student.getEmail());
        helper.setSubject("Admission Confirmed - " + collegeName);
        helper.setText(buildPlainText(student), buildHtml(student));   // plain-text fallback + HTML

        mailSender.send(mimeMessage);
    }

    private String buildPlainText(Student s) {
        return "Hello " + s.getName() + ",\n"
                + "Your admission to " + collegeName + " is confirmed.\n"
                + "Course: " + s.getCourse() + "\n"
                + "Admission No: " + s.getAdmissionNumber() + "\n"
                + "Admission Date: " + s.getAdmissionDate();
    }

    private String buildHtml(Student s) {
        return "<html><body style='margin:0;padding:0;background:#f4f6f8;font-family:Arial,sans-serif;'>"
                + "<table width='100%' cellpadding='0' cellspacing='0'><tr><td align='center' style='padding:24px;'>"
                + "<table width='560' cellpadding='0' cellspacing='0' style='background:#ffffff;border-radius:8px;overflow:hidden;'>"
                + "<tr><td style='background:#1f4e79;color:#ffffff;padding:20px;text-align:center;font-size:22px;'>"
                + collegeName + "</td></tr>"
                + "<tr><td style='padding:24px;color:#333333;font-size:15px;line-height:1.6;'>"
                + "<h2 style='margin-top:0;color:#1f4e79;'>Admission Confirmed &#127891;</h2>"
                + "<p>Dear <b>" + s.getName() + "</b>,</p>"
                + "<p>Congratulations! Your admission has been confirmed. Your details are below:</p>"
                + "<table width='100%' cellpadding='8' cellspacing='0' style='border-collapse:collapse;'>"
                + row("Admission No", s.getAdmissionNumber())
                + row("Course", s.getCourse())
                + row("Admission Date", String.valueOf(s.getAdmissionDate()))
                + row("Registered Email", s.getEmail())
                + "</table>"
                + "<p style='margin-top:24px;'>Please carry your admission number on the first day of class.</p>"
                + "<p>Regards,<br><b>Admissions Office</b></p>"
                + "</td></tr>"
                + "<tr><td style='background:#eef1f4;color:#777777;font-size:12px;text-align:center;padding:12px;'>"
                + "This is an automated email. Please do not reply.</td></tr>"
                + "</table></td></tr></table></body></html>";
    }

    private String row(String label, String value) {
        return "<tr><td style='border:1px solid #dddddd;background:#f9fafb;width:40%;'><b>" + label + "</b></td>"
                + "<td style='border:1px solid #dddddd;'>" + value + "</td></tr>";
    }
}
