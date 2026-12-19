package com.example.docprocessing.controller;

import com.example.docprocessing.entity.DocumentChunk;
import com.example.docprocessing.entity.ProcessedDocument;
import com.example.docprocessing.service.DocumentProcessingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentProcessingService service;

    public DocumentController(DocumentProcessingService service) {
        this.service = service;
    }

    // Upload a PDF / DOCX / TXT / HTML file
    @PostMapping("/upload")
    public ResponseEntity<ProcessedDocument> upload(@RequestParam("file") MultipartFile file,
                                                    @RequestParam(defaultValue = "100") int chunkSize)
            throws IOException {
        ProcessedDocument result = service.process(file.getOriginalFilename(), file.getContentType(),
                file.getBytes(), chunkSize);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    // Send plain text as JSON (easy to test without a file)
    @PostMapping("/text")
    public ResponseEntity<ProcessedDocument> text(@RequestBody Map<String, String> body,
                                                  @RequestParam(defaultValue = "100") int chunkSize) {
        String fileName = body.getOrDefault("fileName", "sample.txt");
        byte[] bytes = body.getOrDefault("content", "").getBytes(StandardCharsets.UTF_8);
        ProcessedDocument result = service.process(fileName, "text/plain", bytes, chunkSize);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @GetMapping
    public List<ProcessedDocument> all() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ProcessedDocument one(@PathVariable Long id) {
        return service.find(id);
    }

    @GetMapping("/{id}/chunks")
    public List<DocumentChunk> chunks(@PathVariable Long id) {
        return service.findChunks(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
