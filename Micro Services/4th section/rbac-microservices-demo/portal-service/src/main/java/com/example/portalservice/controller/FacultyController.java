package com.example.portalservice.controller;

import com.example.portalservice.entity.Grade;
import com.example.portalservice.service.PortalService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/faculty")
public class FacultyController {

    private final PortalService portalService;

    public FacultyController(PortalService portalService) {
        this.portalService = portalService;
    }

    @PostMapping("/grades")
    public ResponseEntity<Grade> assignGrade(@RequestBody Grade grade, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(portalService.assignGrade(grade, authentication.getName()));
    }

    @GetMapping("/grades")
    public List<Grade> listAllGrades() {
        return portalService.listAllGrades();
    }
}
