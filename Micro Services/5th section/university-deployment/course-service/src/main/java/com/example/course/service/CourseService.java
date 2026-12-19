package com.example.course.service;

import com.example.course.entity.Course;
import com.example.course.repository.CourseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public Course addCourse(Course course) {
        course.setId(null);
        return courseRepository.save(course);
    }

    public List<Course> getCourses(String department) {
        return department == null
                ? courseRepository.findAll()
                : courseRepository.findByDepartment(department);
    }

    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Course not found with id " + id));
    }

    public Course updateCourse(Long id, Course updated) {
        Course course = getCourseById(id);
        course.setTitle(updated.getTitle());
        course.setDepartment(updated.getDepartment());
        course.setCredits(updated.getCredits());
        return courseRepository.save(course);
    }

    public void deleteCourse(Long id) {
        courseRepository.delete(getCourseById(id));
    }
}
