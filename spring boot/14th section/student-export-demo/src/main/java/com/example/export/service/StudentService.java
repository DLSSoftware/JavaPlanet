package com.example.export.service;

import com.example.export.entity.Student;
import com.example.export.repository.StudentRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class StudentService {

    private static final String[] HEADERS =
            {"ID", "Name", "Email", "Course", "Department", "Marks", "Admission Date"};

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // ---------------- Student operations ----------------

    public Student add(Student student) {
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new IllegalArgumentException("Email already registered: " + student.getEmail());
        }
        return studentRepository.save(student);
    }

    // Adds many students at once - handy for creating sample data; duplicates are skipped
    public List<Student> addAll(List<Student> students) {
        List<Student> saved = new ArrayList<>();
        for (Student s : students) {
            if (!studentRepository.existsByEmail(s.getEmail())) {
                saved.add(studentRepository.save(s));
            }
        }
        return saved;
    }

    public List<Student> getAll() {
        return studentRepository.findAll();
    }

    // Used by both exports: all students, or only one course when a filter is given
    private List<Student> findForExport(String course) {
        if (course == null || course.isBlank()) {
            return studentRepository.findAll();
        }
        return studentRepository.findByCourseIgnoreCase(course);
    }

    // ---------------- CSV export ----------------

    public byte[] exportCsv(String course) {
        List<Student> students = findForExport(course);

        StringBuilder csv = new StringBuilder();
        csv.append('\uFEFF');                                  // UTF-8 BOM so Excel shows special characters correctly
        csv.append(String.join(",", HEADERS)).append("\r\n");

        for (Student s : students) {
            csv.append(s.getId()).append(',')
               .append(csvValue(s.getName())).append(',')
               .append(csvValue(s.getEmail())).append(',')
               .append(csvValue(s.getCourse())).append(',')
               .append(csvValue(s.getDepartment())).append(',')
               .append(s.getMarks() == null ? "" : s.getMarks()).append(',')
               .append(s.getAdmissionDate() == null ? "" : s.getAdmissionDate())
               .append("\r\n");
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    // CSV rule (RFC 4180): wrap in quotes if the value has a comma, quote or line break; double any quote inside
    private String csvValue(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    // ---------------- Excel export ----------------

    public byte[] exportExcel(String course) throws IOException {
        List<Student> students = findForExport(course);

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Students");

            // ----- styles -----
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setBorderBottom(BorderStyle.THIN);

            CreationHelper helper = workbook.getCreationHelper();
            CellStyle dateStyle = workbook.createCellStyle();
            dateStyle.setDataFormat(helper.createDataFormat().getFormat("dd-mmm-yyyy"));

            Font boldFont = workbook.createFont();
            boldFont.setBold(true);
            CellStyle summaryStyle = workbook.createCellStyle();
            summaryStyle.setFont(boldFont);

            CellStyle averageStyle = workbook.createCellStyle();
            averageStyle.setFont(boldFont);
            averageStyle.setDataFormat(helper.createDataFormat().getFormat("0.00"));

            // ----- header row -----
            Row header = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(HEADERS[i]);
                cell.setCellStyle(headerStyle);
            }

            // ----- data rows -----
            int rowNum = 1;
            for (Student s : students) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(s.getId());
                row.createCell(1).setCellValue(nullSafe(s.getName()));
                row.createCell(2).setCellValue(nullSafe(s.getEmail()));
                row.createCell(3).setCellValue(nullSafe(s.getCourse()));
                row.createCell(4).setCellValue(nullSafe(s.getDepartment()));
                if (s.getMarks() != null) {
                    row.createCell(5).setCellValue(s.getMarks());      // real number, so Excel can calculate
                }
                if (s.getAdmissionDate() != null) {
                    Cell dateCell = row.createCell(6);
                    dateCell.setCellValue(s.getAdmissionDate());       // real date, formatted by the style
                    dateCell.setCellStyle(dateStyle);
                }
            }

            // ----- summary rows (Excel formulas) -----
            if (!students.isEmpty()) {
                int last = rowNum;                                     // last data row number in Excel terms (1-based)
                Row total = sheet.createRow(rowNum++);
                Cell label = total.createCell(4);
                label.setCellValue("Total students");
                label.setCellStyle(summaryStyle);
                Cell count = total.createCell(5);
                count.setCellFormula("COUNTA(B2:B" + last + ")");
                count.setCellStyle(summaryStyle);

                Row avg = sheet.createRow(rowNum);
                Cell avgLabel = avg.createCell(4);
                avgLabel.setCellValue("Average marks");
                avgLabel.setCellStyle(summaryStyle);
                Cell avgValue = avg.createCell(5);
                avgValue.setCellFormula("AVERAGE(F2:F" + last + ")");
                avgValue.setCellStyle(averageStyle);
            }

            // ----- usability -----
            sheet.createFreezePane(0, 1);                              // header stays visible while scrolling
            sheet.setAutoFilter(new CellRangeAddress(0, 0, 0, HEADERS.length - 1));
            for (int i = 0; i < HEADERS.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }

    public String reportFileName(String extension, String course) {
        String suffix = (course == null || course.isBlank()) ? "" : "-" + course.replaceAll("\\s+", "_");
        return "student-report" + suffix + "-" + LocalDate.now() + "." + extension;
    }
}
