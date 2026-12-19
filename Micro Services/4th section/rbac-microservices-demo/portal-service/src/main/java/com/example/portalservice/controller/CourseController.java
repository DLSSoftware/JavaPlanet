package com.example.portalservice.controller;

import com.example.portalservice.entity.Course;
import com.example.portalservice.service.PortalService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final PortalService portalService;

    public CourseController(PortalService portalService) {
        this.portalService = portalService;
    }

    @GetMapping
    public List<Course> listCourses() {
        return portalService.listCourses();
    }
}
