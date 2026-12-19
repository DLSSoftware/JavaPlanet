package com.example.multimodal.controller;

import com.example.multimodal.entity.AnalysisRecord;
import com.example.multimodal.service.AnalysisHistoryService;
import com.example.multimodal.service.AudioAnalysisService;
import com.example.multimodal.service.DocumentAnalysisService;
import com.example.multimodal.service.ImageAnalysisService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class MultimodalController {

    public record QuestionRequest(String question) {
    }

    private final ImageAnalysisService imageService;
    private final DocumentAnalysisService documentService;
    private final AudioAnalysisService audioService;
    private final AnalysisHistoryService historyService;

    public MultimodalController(ImageAnalysisService imageService,
                                DocumentAnalysisService documentService,
                                AudioAnalysisService audioService,
                                AnalysisHistoryService historyService) {
        this.imageService = imageService;
        this.documentService = documentService;
        this.audioService = audioService;
        this.historyService = historyService;
    }

    // form-data: file (required), question (optional)
    @PostMapping("/image/analyze")
    public AnalysisRecord analyzeImage(@RequestParam("file") MultipartFile file,
                                       @RequestParam(value = "question", required = false) String question) {
        return imageService.analyze(file, question);
    }

    @PostMapping("/document/analyze")
    public AnalysisRecord analyzeDocument(@RequestParam("file") MultipartFile file,
                                          @RequestParam(value = "question", required = false) String question) {
        return documentService.analyze(file, question);
    }

    @PostMapping("/audio/analyze")
    public AnalysisRecord analyzeAudio(@RequestParam("file") MultipartFile file,
                                       @RequestParam(value = "question", required = false) String question) {
        return audioService.analyze(file, question);
    }

    // follow-up question on a stored document or audio transcript
    @PostMapping("/analyses/{id}/ask")
    public Map<String, Object> ask(@PathVariable Long id, @RequestBody QuestionRequest request) {
        String answer = historyService.ask(id, request.question());
        return Map.of("id", id, "question", request.question(), "answer", answer);
    }

    @GetMapping("/analyses")
    public List<AnalysisRecord> list(@RequestParam(required = false) String type) {
        return historyService.list(type);
    }

    @GetMapping("/analyses/{id}")
    public AnalysisRecord get(@PathVariable Long id) {
        return historyService.get(id);
    }
}
