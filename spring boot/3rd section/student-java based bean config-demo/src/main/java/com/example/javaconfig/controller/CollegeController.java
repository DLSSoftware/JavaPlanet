package com.example.javaconfig.controller;

import com.example.javaconfig.model.College;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/college")
public class CollegeController {

    private final College college;   // same single College bean (singleton)

    public CollegeController(College college) {
        this.college = college;
    }

    @GetMapping
    public College getCollege() {
        return college;
    }
}
