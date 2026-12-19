package com.javaplanet.compositekey.service;

import com.javaplanet.compositekey.entity.Course;
import com.javaplanet.compositekey.entity.Student;
import com.javaplanet.compositekey.entity.StudentCourse;
import com.javaplanet.compositekey.entity.StudentCourseId;
import com.javaplanet.compositekey.repository.CourseRepository;
import com.javaplanet.compositekey.repository.StudentCourseRepository;
import com.javaplanet.compositekey.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class StudentCourseService {

    private final StudentCourseRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public StudentCourseService(StudentCourseRepository enrollmentRepository,
                                StudentRepository studentRepository,
                                CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    // request body carries student.id, course.id and grade
    public StudentCourse enroll(StudentCourse request) {
        if (request.getStudent() == null || request.getStudent().getId() == null
                || request.getCourse() == null || request.getCourse().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "student.id and course.id are required");
        }

        Long studentId = request.getStudent().getId();
        Long courseId = request.getCourse().getId();

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found: " + studentId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found: " + courseId));

        StudentCourseId key = new StudentCourseId(studentId, courseId);
        if (enrollmentRepository.existsById(key)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Student is already enrolled in this course");
        }

        StudentCourse enrollment = new StudentCourse();
        enrollment.setId(key);
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setEnrolledDate(LocalDate.now());
        enrollment.setGrade(request.getGrade());
        return enrollmentRepository.save(enrollment);
    }

    public List<StudentCourse> getAll() {
        return enrollmentRepository.findAll();
    }

    public List<StudentCourse> getByStudent(Long studentId) {
        return enrollmentRepository.findByIdStudentId(studentId);
    }

    public List<StudentCourse> getByCourse(Long courseId) {
        return enrollmentRepository.findByIdCourseId(courseId);
    }

    public StudentCourse getOne(Long studentId, Long courseId) {
        return enrollmentRepository.findById(new StudentCourseId(studentId, courseId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enrollment not found"));
    }

    public StudentCourse updateGrade(Long studentId, Long courseId, String grade) {
        StudentCourse enrollment = getOne(studentId, courseId);
        enrollment.setGrade(grade);
        return enrollmentRepository.save(enrollment);
    }

    public void delete(Long studentId, Long courseId) {
        StudentCourse enrollment = getOne(studentId, courseId);
        enrollmentRepository.delete(enrollment);
    }
}
