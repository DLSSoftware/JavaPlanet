package com.example.portalservice.service;

import com.example.portalservice.entity.Course;
import com.example.portalservice.entity.Grade;
import com.example.portalservice.repository.CourseRepository;
import com.example.portalservice.repository.GradeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PortalService {

    private final CourseRepository courseRepository;
    private final GradeRepository gradeRepository;

    public PortalService(CourseRepository courseRepository, GradeRepository gradeRepository) {
        this.courseRepository = courseRepository;
        this.gradeRepository = gradeRepository;
    }

    // ---- Admin ----
    public Course createCourse(Course course) {
        return courseRepository.save(course);
    }

    public void deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found");
        }
        courseRepository.deleteById(id);
    }

    // ---- Common (any logged-in role) ----
    public List<Course> listCourses() {
        return courseRepository.findAll();
    }

    // ---- Faculty ----
    public Grade assignGrade(Grade grade, String facultyUsername) {
        if (!courseRepository.existsById(grade.getCourseId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found");
        }
        grade.setGradedBy(facultyUsername);
        return gradeRepository.save(grade);
    }

    public List<Grade> listAllGrades() {
        return gradeRepository.findAll();
    }

    // ---- Student ----
    public List<Grade> myGrades(String studentUsername) {
        return gradeRepository.findByStudentName(studentUsername);
    }
}
