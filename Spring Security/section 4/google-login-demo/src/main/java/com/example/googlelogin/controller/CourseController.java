package com.example.googlelogin.controller;

import com.example.googlelogin.entity.Course;
import com.example.googlelogin.service.CourseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    // Any signed-in student or faculty member
    @GetMapping("/api/courses")
    public List<Course> courses() {
        return courseService.findAll();
    }

    // Only FACULTY (rule is in the SecurityFilterChain: /api/faculty/** -> hasRole FACULTY)
    @PostMapping("/api/faculty/courses")
    public ResponseEntity<Course> createCourse(@RequestBody Map<String, String> body,
                                               @AuthenticationPrincipal OidcUser oidcUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(courseService.create(body, oidcUser.getEmail()));
    }
}
