package com.example.universitymcp.service;

import com.example.universitymcp.entity.Course;
import com.example.universitymcp.entity.Enrollment;
import com.example.universitymcp.entity.Student;
import com.example.universitymcp.repository.CourseRepository;
import com.example.universitymcp.repository.EnrollmentRepository;
import com.example.universitymcp.repository.StudentRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Normal Spring service. Every method marked with @Tool is also published
 * as an MCP tool, so AI clients and the REST controller use the same logic.
 */
@Service
public class UniversityService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public UniversityService(StudentRepository studentRepository,
                             CourseRepository courseRepository,
                             EnrollmentRepository enrollmentRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    // ---------------------------------------------------------------
    // Students
    // ---------------------------------------------------------------

    @Tool(name = "add_student", description = "Registers a new student in the university")
    public Student addStudent(
            @ToolParam(description = "Full name of the student") String name,
            @ToolParam(description = "Unique email address of the student") String email,
            @ToolParam(description = "Department name, for example Computer Science") String department,
            @ToolParam(description = "Year of study, 1 to 4") int yearOfStudy) {
        if (name == null || name.isBlank() || email == null || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Student name and email are required");
        }
        if (studentRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A student with this email already exists");
        }
        Student student = new Student();
        student.setName(name);
        student.setEmail(email);
        student.setDepartment(department);
        student.setYearOfStudy(yearOfStudy);
        return studentRepository.save(student);
    }

    public Student addStudent(Student student) {
        return addStudent(student.getName(), student.getEmail(), student.getDepartment(), student.getYearOfStudy());
    }

    @Tool(name = "get_student", description = "Finds a student by student id")
    public Student getStudent(@ToolParam(description = "Student id") Long studentId) {
        return studentRepository.findById(studentId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found: " + studentId));
    }

    @Tool(name = "search_students", description = "Lists students of a department. Leave the department empty to list all students")
    public List<Student> searchStudents(
            @ToolParam(description = "Department name, or empty for all departments", required = false) String department) {
        if (department == null || department.isBlank()) {
            return studentRepository.findAll();
        }
        return studentRepository.findByDepartmentIgnoreCase(department.trim());
    }

    // ---------------------------------------------------------------
    // Courses
    // ---------------------------------------------------------------

    @Tool(name = "add_course", description = "Creates a new course in the university catalog")
    public Course addCourse(
            @ToolParam(description = "Unique course code, for example CS101") String code,
            @ToolParam(description = "Course title") String title,
            @ToolParam(description = "Department that offers the course") String department,
            @ToolParam(description = "Number of credits") int credits) {
        if (code == null || code.isBlank() || title == null || title.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Course code and title are required");
        }
        if (courseRepository.existsByCodeIgnoreCase(code)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A course with this code already exists");
        }
        Course course = new Course();
        course.setCode(code.trim().toUpperCase());
        course.setTitle(title);
        course.setDepartment(department);
        course.setCredits(credits);
        return courseRepository.save(course);
    }

    public Course addCourse(Course course) {
        return addCourse(course.getCode(), course.getTitle(), course.getDepartment(), course.getCredits());
    }

    @Tool(name = "list_courses", description = "Lists courses of a department. Leave the department empty to list all courses")
    public List<Course> listCourses(
            @ToolParam(description = "Department name, or empty for all departments", required = false) String department) {
        if (department == null || department.isBlank()) {
            return courseRepository.findAll();
        }
        return courseRepository.findByDepartmentIgnoreCase(department.trim());
    }

    // ---------------------------------------------------------------
    // Enrollments
    // ---------------------------------------------------------------

    @Tool(name = "enroll_student", description = "Enrolls a student in a course")
    public Enrollment enrollStudent(
            @ToolParam(description = "Student id") Long studentId,
            @ToolParam(description = "Course code, for example CS101") String courseCode) {
        Student student = getStudent(studentId);
        Course course = courseRepository.findByCodeIgnoreCase(courseCode).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found: " + courseCode));
        if (enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), course.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Student is already enrolled in this course");
        }
        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(student.getId());
        enrollment.setCourseId(course.getId());
        enrollment.setEnrolledOn(LocalDate.now());
        return enrollmentRepository.save(enrollment);
    }

    @Tool(name = "get_student_enrollments", description = "Lists the courses a student is enrolled in")
    public List<Map<String, Object>> getStudentEnrollments(
            @ToolParam(description = "Student id") Long studentId) {
        getStudent(studentId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Enrollment enrollment : enrollmentRepository.findByStudentId(studentId)) {
            Course course = courseRepository.findById(enrollment.getCourseId()).orElse(null);
            if (course == null) {
                continue;
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("courseCode", course.getCode());
            row.put("title", course.getTitle());
            row.put("credits", course.getCredits());
            row.put("enrolledOn", enrollment.getEnrolledOn().toString());
            result.add(row);
        }
        return result;
    }

    // ---------------------------------------------------------------
    // Summary
    // ---------------------------------------------------------------

    @Tool(name = "get_university_summary", description = "Returns the total number of students, courses and enrollments")
    public Map<String, Object> getUniversitySummary() {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalStudents", studentRepository.count());
        summary.put("totalCourses", courseRepository.count());
        summary.put("totalEnrollments", enrollmentRepository.count());
        return summary;
    }

    // ---------------------------------------------------------------
    // Sample data
    // ---------------------------------------------------------------

    public void seedSampleData() {
        if (studentRepository.count() > 0) {
            return;
        }
        Student s1 = addStudent("Ravi Kumar", "ravi.kumar@university.edu", "Computer Science", 2);
        addStudent("Anita Sharma", "anita.sharma@university.edu", "Computer Science", 3);
        addStudent("John Mathew", "john.mathew@university.edu", "Mechanical", 1);

        addCourse("CS101", "Introduction to Programming", "Computer Science", 4);
        addCourse("CS201", "Data Structures", "Computer Science", 4);
        addCourse("ME101", "Engineering Mechanics", "Mechanical", 3);

        enrollStudent(s1.getId(), "CS101");
        enrollStudent(s1.getId(), "CS201");
    }
}
