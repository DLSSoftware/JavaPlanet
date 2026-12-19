package com.example.portalservice.controller;

import com.example.portalservice.entity.Course;
import com.example.portalservice.service.PortalService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final PortalService portalService;

    public AdminController(PortalService portalService) {
        this.portalService = portalService;
    }

    @PostMapping("/courses")
    public ResponseEntity<Course> createCourse(@RequestBody Course course) {
        return ResponseEntity.status(HttpStatus.CREATED).body(portalService.createCourse(course));
    }

    @DeleteMapping("/courses/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        portalService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }
}
