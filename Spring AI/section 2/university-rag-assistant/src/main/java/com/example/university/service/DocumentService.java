package com.example.university.service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.example.university.entity.UniversityDocument;
import com.example.university.repository.UniversityDocumentRepository;

@Service
public class DocumentService {

    private final UniversityDocumentRepository documentRepository;
    private final SimpleVectorStore vectorStore;
    private final String vectorFile;

    public DocumentService(UniversityDocumentRepository documentRepository,
                           SimpleVectorStore vectorStore,
                           @Value("${app.vector-store-file}") String vectorFile) {
        this.documentRepository = documentRepository;
        this.vectorStore = vectorStore;
        this.vectorFile = vectorFile;
    }

    // Upload a real PDF: page numbers come from the PDF reader
    public UniversityDocument ingestPdf(MultipartFile file, String title, String documentType,
                                        String courseCode, String academicYear) throws IOException {
        List<Document> pages = new PagePdfDocumentReader(new ByteArrayResource(file.getBytes())).get();
        String docTitle = (title == null || title.isBlank()) ? file.getOriginalFilename() : title;
        return ingest(docTitle, documentType, courseCode, academicYear, file.getOriginalFilename(), pages);
    }

    // Quick testing without a PDF: every string in the list is treated as one page
    public UniversityDocument ingestPages(String title, String documentType, String courseCode,
                                          String academicYear, List<String> pageTexts) {
        List<Document> pages = new ArrayList<>();
        for (int i = 0; i < pageTexts.size(); i++) {
            if (pageTexts.get(i) == null || pageTexts.get(i).isBlank()) {
                continue;
            }
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("page_number", i + 1);
            pages.add(new Document(pageTexts.get(i), metadata));
        }
        return ingest(title, documentType, courseCode, academicYear, title + " (text)", pages);
    }

    // Pipeline: Read pages -> Split into chunks -> Add citation metadata -> Embed and store
    private UniversityDocument ingest(String title, String documentType, String courseCode,
                                      String academicYear, String fileName, List<Document> pages) {
        String type = documentType == null ? "" : documentType.trim().toUpperCase();
        if (!type.equals("SYLLABUS") && !type.equals("REGULATION")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "documentType must be SYLLABUS or REGULATION");
        }
        if (title == null || title.isBlank() || pages.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "title and at least one page of text are required");
        }
        String course = (courseCode == null || courseCode.isBlank()) ? "GENERAL" : courseCode.trim().toUpperCase();
        String year = (academicYear == null || academicYear.isBlank()) ? "ALL" : academicYear.trim();

        UniversityDocument meta = new UniversityDocument();
        meta.setTitle(title);
        meta.setDocumentType(type);
        meta.setCourseCode(course);
        meta.setAcademicYear(year);
        meta.setFileName(fileName);
        meta = documentRepository.save(meta);

        List<Document> chunks = new TokenTextSplitter().apply(pages);
        for (Document chunk : chunks) {
            // This metadata is what makes the citations possible
            chunk.getMetadata().put("documentId", String.valueOf(meta.getId()));
            chunk.getMetadata().put("title", title);
            chunk.getMetadata().put("documentType", type);
            chunk.getMetadata().put("courseCode", course);
            chunk.getMetadata().put("academicYear", year);
        }
        vectorStore.add(chunks);
        vectorStore.save(new File(vectorFile));

        meta.setTotalPages(pages.size());
        meta.setChunkCount(chunks.size());
        return documentRepository.save(meta);
    }

    public List<UniversityDocument> findAll(String documentType) {
        if (documentType == null || documentType.isBlank()) {
            return documentRepository.findAll();
        }
        return documentRepository.findByDocumentType(documentType.trim().toUpperCase());
    }
}
