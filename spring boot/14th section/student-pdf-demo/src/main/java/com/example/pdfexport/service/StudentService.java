package com.example.pdfexport.service;

import com.example.pdfexport.entity.Student;
import com.example.pdfexport.entity.SubjectMark;
import com.example.pdfexport.repository.StudentRepository;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.HeaderFooter;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;

@Service
public class StudentService {

    private static final Color PRIMARY = new Color(31, 78, 121);
    private static final Color LIGHT = new Color(238, 241, 244);
    private static final Color GREEN = new Color(30, 130, 76);
    private static final Color RED = new Color(192, 57, 43);

    private final StudentRepository studentRepository;

    @Value("${app.college.name}")
    private String collegeName;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // ---------------- Student operations ----------------

    @Transactional
    public Student create(Student student) {
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new IllegalArgumentException("Email already registered: " + student.getEmail());
        }
        // Link every mark to its student and apply the default maximum
        if (student.getMarks() != null) {
            for (SubjectMark m : student.getMarks()) {
                m.setStudent(student);
                if (m.getMaxMarks() == null) {
                    m.setMaxMarks(100);
                }
            }
        }
        return studentRepository.save(student);
    }

    @Transactional(readOnly = true)
    public List<Student> getAll() {
        List<Student> students = studentRepository.findAll();
        students.forEach(s -> s.getMarks().size());   // load marks before the transaction ends
        return students;
    }

    @Transactional(readOnly = true)
    public Student getById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + id));
        student.getMarks().size();
        return student;
    }

    // ---------------- PDF generation ----------------

    @Transactional(readOnly = true)
    public byte[] generateAcademicReport(Long id) throws DocumentException {
        Student student = getById(id);
        List<SubjectMark> marks = student.getMarks();

        // ----- calculations -----
        int total = 0;
        int maxTotal = 0;
        boolean allSubjectsPassed = true;
        for (SubjectMark m : marks) {
            total += m.getMarks();
            maxTotal += m.getMaxMarks();
            if (percent(m.getMarks(), m.getMaxMarks()) < 40) {
                allSubjectsPassed = false;
            }
        }
        double overallPercent = maxTotal == 0 ? 0 : percent(total, maxTotal);
        boolean pass = !marks.isEmpty() && allSubjectsPassed;

        // ----- fonts -----
        Font collegeFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, PRIMARY);
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.DARK_GRAY);
        Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.DARK_GRAY);
        Font textFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
        Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
        Font smallFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, Color.GRAY);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 40, 40, 50, 50);
        PdfWriter.getInstance(document, out);

        // page number in the footer
        HeaderFooter footer = new HeaderFooter(new Phrase("Page ", smallFont), true);
        footer.setAlignment(Element.ALIGN_CENTER);
        footer.setBorder(Rectangle.NO_BORDER);
        document.setFooter(footer);

        document.open();

        // ----- title -----
        Paragraph college = new Paragraph(collegeName, collegeFont);
        college.setAlignment(Element.ALIGN_CENTER);
        document.add(college);

        Paragraph title = new Paragraph("ACADEMIC REPORT", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(16);
        document.add(title);

        // ----- student details (2 label/value pairs per row) -----
        PdfPTable details = new PdfPTable(new float[]{1.2f, 2.3f, 1.2f, 2.3f});
        details.setWidthPercentage(100);
        addDetail(details, "Student ID", String.valueOf(student.getId()), labelFont, textFont);
        addDetail(details, "Name", student.getName(), labelFont, textFont);
        addDetail(details, "Email", student.getEmail(), labelFont, textFont);
        addDetail(details, "Course", nullSafe(student.getCourse()), labelFont, textFont);
        addDetail(details, "Department", nullSafe(student.getDepartment()), labelFont, textFont);
        addDetail(details, "Admission Date", String.valueOf(student.getAdmissionDate() == null ? "" : student.getAdmissionDate()),
                labelFont, textFont);
        document.add(details);

        // ----- marks table -----
        Paragraph marksTitle = new Paragraph("Subject-wise Performance", titleFont);
        marksTitle.setSpacingBefore(18);
        marksTitle.setSpacingAfter(8);
        document.add(marksTitle);

        PdfPTable table = new PdfPTable(new float[]{0.6f, 3f, 1.2f, 1.2f, 1.2f, 1f});
        table.setWidthPercentage(100);
        String[] heads = {"#", "Subject", "Marks", "Max", "Percent", "Grade"};
        for (String h : heads) {
            PdfPCell cell = new PdfPCell(new Phrase(h, headFont));
            cell.setBackgroundColor(PRIMARY);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(6);
            table.addCell(cell);
        }
        table.setHeaderRows(1);   // header repeats on every page

        int index = 1;
        for (SubjectMark m : marks) {
            Color rowColor = (index % 2 == 0) ? LIGHT : Color.WHITE;
            double p = percent(m.getMarks(), m.getMaxMarks());
            addBodyCell(table, String.valueOf(index), textFont, rowColor, Element.ALIGN_CENTER);
            addBodyCell(table, m.getSubjectName(), textFont, rowColor, Element.ALIGN_LEFT);
            addBodyCell(table, String.valueOf(m.getMarks()), textFont, rowColor, Element.ALIGN_CENTER);
            addBodyCell(table, String.valueOf(m.getMaxMarks()), textFont, rowColor, Element.ALIGN_CENTER);
            addBodyCell(table, String.format("%.1f%%", p), textFont, rowColor, Element.ALIGN_CENTER);
            addBodyCell(table, grade(p), textFont, rowColor, Element.ALIGN_CENTER);
            index++;
        }
        document.add(table);

        // ----- summary -----
        PdfPTable summary = new PdfPTable(new float[]{2f, 1f});
        summary.setWidthPercentage(50);
        summary.setHorizontalAlignment(Element.ALIGN_RIGHT);
        summary.setSpacingBefore(14);
        addSummary(summary, "Total Marks", total + " / " + maxTotal, labelFont, textFont);
        addSummary(summary, "Percentage", String.format("%.2f%%", overallPercent), labelFont, textFont);
        addSummary(summary, "Overall Grade", marks.isEmpty() ? "-" : grade(overallPercent), labelFont, textFont);

        Font resultFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, pass ? GREEN : RED);
        addSummary(summary, "Result", marks.isEmpty() ? "NO MARKS" : (pass ? "PASS" : "FAIL"), labelFont, resultFont);
        document.add(summary);

        // ----- footer note -----
        Paragraph note = new Paragraph(
                "Pass mark: 40% in every subject.  Report generated on " + LocalDate.now()
                        + ". This is a system-generated document.", smallFont);
        note.setSpacingBefore(30);
        document.add(note);

        document.close();
        return out.toByteArray();
    }

    // ---------------- helpers ----------------

    private double percent(int marks, int max) {
        return max == 0 ? 0 : (marks * 100.0) / max;
    }

    private String grade(double percent) {
        if (percent >= 90) return "A+";
        if (percent >= 80) return "A";
        if (percent >= 70) return "B";
        if (percent >= 60) return "C";
        if (percent >= 40) return "D";
        return "F";
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }

    private void addDetail(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell l = new PdfPCell(new Phrase(label, labelFont));
        l.setBorder(Rectangle.BOTTOM);
        l.setBorderColor(Color.LIGHT_GRAY);
        l.setPadding(6);
        table.addCell(l);

        PdfPCell v = new PdfPCell(new Phrase(value, valueFont));
        v.setBorder(Rectangle.BOTTOM);
        v.setBorderColor(Color.LIGHT_GRAY);
        v.setPadding(6);
        table.addCell(v);
    }

    private void addBodyCell(PdfPTable table, String text, Font font, Color background, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(background);
        cell.setHorizontalAlignment(align);
        cell.setPadding(6);
        cell.setBorderColor(Color.LIGHT_GRAY);
        table.addCell(cell);
    }

    private void addSummary(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell l = new PdfPCell(new Phrase(label, labelFont));
        l.setBackgroundColor(LIGHT);
        l.setPadding(6);
        l.setBorderColor(Color.LIGHT_GRAY);
        table.addCell(l);

        PdfPCell v = new PdfPCell(new Phrase(value, valueFont));
        v.setHorizontalAlignment(Element.ALIGN_CENTER);
        v.setPadding(6);
        v.setBorderColor(Color.LIGHT_GRAY);
        table.addCell(v);
    }
}
