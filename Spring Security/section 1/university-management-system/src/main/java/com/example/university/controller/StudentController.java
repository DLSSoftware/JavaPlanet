package com.example.university.controller;

import com.example.university.entity.Course;
import com.example.university.entity.UserAccount;
import com.example.university.service.CourseService;
import com.example.university.service.UserAccountService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

// STUDENT only (rule "/api/student/**" in SecurityConfig)
@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final CourseService courseService;
    private final UserAccountService userAccountService;

    public StudentController(CourseService courseService, UserAccountService userAccountService) {
        this.courseService = courseService;
        this.userAccountService = userAccountService;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(Authentication authentication) {
        UserAccount student = userAccountService.findByUsername(authentication.getName()).orElseThrow();
        return Map.of(
                "message", "Welcome to the student dashboard, " + student.getFullName(),
                "department", student.getDepartment(),
                "availableCourses", courseService.getAll().size());
    }

    @GetMapping("/courses")
    public List<Course> courses() {
        return courseService.getAll();
    }
}
