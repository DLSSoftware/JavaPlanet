package com.example.resumeextractor.controller;

import com.example.resumeextractor.entity.ResumeProfile;
import com.example.resumeextractor.service.ResumeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeService service;

    public ResumeController(ResumeService service) {
        this.service = service;
    }

    // Request body kept as a small record so no extra dto package is needed
    public record ResumeRequest(String resumeText) {}

    @PostMapping("/extract")
    public ResumeProfile extract(@RequestBody ResumeRequest request) {
        return service.extractAndSave(request.resumeText());
    }

    @PostMapping("/skills")
    public List<String> skills(@RequestBody ResumeRequest request) {
        return service.extractSkills(request.resumeText());
    }

    @PostMapping("/summary")
    public Map<String, Object> summary(@RequestBody ResumeRequest request) {
        return service.summarize(request.resumeText());
    }

    @GetMapping
    public List<ResumeProfile> all() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ResumeProfile one(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/search")
    public List<ResumeProfile> search(@RequestParam String skill) {
        return service.searchBySkill(skill);
    }
}
