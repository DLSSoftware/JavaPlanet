package com.example.university.controller;

import com.example.university.entity.Course;
import com.example.university.entity.UserAccount;
import com.example.university.service.CourseService;
import com.example.university.service.UserAccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

// FACULTY and ADMIN (rule "/api/faculty/**" in SecurityConfig)
@RestController
@RequestMapping("/api/faculty")
public class FacultyController {

    private final CourseService courseService;
    private final UserAccountService userAccountService;

    public FacultyController(CourseService courseService, UserAccountService userAccountService) {
        this.courseService = courseService;
        this.userAccountService = userAccountService;
    }

    // Courses taught by the logged-in faculty member
    @GetMapping("/courses")
    public List<Course> myCourses(Authentication authentication) {
        return courseService.getByFaculty(authentication.getName());
    }

    @PostMapping("/courses")
    public ResponseEntity<?> createCourse(@RequestBody Course course, Authentication authentication) {
        try {
            Course saved = courseService.create(course, authentication.getName());
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/students")
    public List<UserAccount> students() {
        return userAccountService.getByRole("STUDENT");
    }
}
