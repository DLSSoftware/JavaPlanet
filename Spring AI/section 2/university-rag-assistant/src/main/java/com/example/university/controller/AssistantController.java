package com.example.university.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.university.entity.QuestionLog;
import com.example.university.service.AssistantService;

@RestController
@RequestMapping("/api/assistant")
public class AssistantController {

    // documentType, courseCode and academicYear are optional filters
    public record AskRequest(String question, String documentType, String courseCode, String academicYear) {
    }

    private final AssistantService assistantService;

    public AssistantController(AssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @PostMapping("/ask")
    public Map<String, Object> ask(@RequestBody AskRequest request) {
        return assistantService.ask(request.question(), request.documentType(),
                request.courseCode(), request.academicYear());
    }

    @GetMapping("/history")
    public List<QuestionLog> history() {
        return assistantService.history();
    }
}
