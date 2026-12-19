package com.example.university.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.university.entity.UniversityDocument;
import com.example.university.service.DocumentService;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    // Each string in "pages" is one page of the document
    public record TextRequest(String title, String documentType, String courseCode,
                              String academicYear, List<String> pages) {
    }

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UniversityDocument upload(@RequestParam("file") MultipartFile file,
                                     @RequestParam(required = false) String title,
                                     @RequestParam String documentType,
                                     @RequestParam(required = false) String courseCode,
                                     @RequestParam(required = false) String academicYear) throws IOException {
        return documentService.ingestPdf(file, title, documentType, courseCode, academicYear);
    }

    @PostMapping("/text")
    public UniversityDocument addText(@RequestBody TextRequest request) {
        return documentService.ingestPages(request.title(), request.documentType(),
                request.courseCode(), request.academicYear(), request.pages());
    }

    @GetMapping
    public List<UniversityDocument> list(@RequestParam(required = false) String documentType) {
        return documentService.findAll(documentType);
    }
}
