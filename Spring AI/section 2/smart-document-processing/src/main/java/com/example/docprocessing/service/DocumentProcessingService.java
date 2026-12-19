package com.example.docprocessing.service;

import com.example.docprocessing.entity.DocumentChunk;
import com.example.docprocessing.entity.ProcessedDocument;
import com.example.docprocessing.repository.DocumentChunkRepository;
import com.example.docprocessing.repository.ProcessedDocumentRepository;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DocumentProcessingService {

    private static final Set<String> STOP_WORDS = Set.of(
            "this", "that", "with", "from", "have", "will", "your", "their", "there", "which",
            "these", "those", "been", "were", "they", "them", "than", "then", "when", "what",
            "where", "also", "into", "such", "must", "should", "would", "could", "about", "each",
            "other", "more", "most", "some", "only", "over", "under", "after", "before", "does");

    private final ProcessedDocumentRepository documentRepository;
    private final DocumentChunkRepository chunkRepository;

    public DocumentProcessingService(ProcessedDocumentRepository documentRepository,
                                     DocumentChunkRepository chunkRepository) {
        this.documentRepository = documentRepository;
        this.chunkRepository = chunkRepository;
    }

    /**
     * ETL pipeline: LOAD -> TRANSFORM (chunk) -> EXTRACT METADATA -> WRITE (MySQL)
     */
    @Transactional
    public ProcessedDocument process(String fileName, String contentType, byte[] bytes, int chunkSize) {

        // 1. LOAD : Apache Tika reads PDF, DOCX, TXT, HTML ... into Document objects
        Resource resource = new ByteArrayResource(bytes) {
            @Override
            public String getFilename() {
                return fileName;
            }
        };
        List<Document> loaded = new TikaDocumentReader(resource).get();

        // 2. TRANSFORM : split the text into token-based chunks
        TokenTextSplitter splitter = new TokenTextSplitter(chunkSize, 50, 5, 10000, true);
        List<Document> chunks = splitter.apply(loaded);

        // 3. EXTRACT METADATA : document level
        String fullText = loaded.stream().map(Document::getText).collect(Collectors.joining("\n"));

        ProcessedDocument document = new ProcessedDocument();
        document.setFileName(fileName);
        document.setContentType(contentType);
        document.setFileSize(bytes.length);
        document.setWordCount(countWords(fullText));
        document.setChunkCount(chunks.size());
        document.setChunkSize(chunkSize);
        document.setKeywords(extractKeywords(fullText, 8));
        ProcessedDocument saved = documentRepository.save(document);

        // 4. EXTRACT METADATA : chunk level, then WRITE
        List<DocumentChunk> rows = new ArrayList<>();
        int index = 1;
        for (Document chunk : chunks) {
            DocumentChunk row = new DocumentChunk();
            row.setDocumentId(saved.getId());
            row.setChunkIndex(index++);
            row.setContent(chunk.getText());
            row.setWordCount(countWords(chunk.getText()));
            row.setKeywords(extractKeywords(chunk.getText(), 5));
            row.setMetadata(chunk.getMetadata().toString());
            rows.add(row);
        }
        chunkRepository.saveAll(rows);
        return saved;
    }

    public List<ProcessedDocument> findAll() {
        return documentRepository.findAll();
    }

    public ProcessedDocument find(Long id) {
        return documentRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found: " + id));
    }

    public List<DocumentChunk> findChunks(Long documentId) {
        find(documentId);
        return chunkRepository.findByDocumentIdOrderByChunkIndex(documentId);
    }

    @Transactional
    public void delete(Long id) {
        ProcessedDocument document = find(id);
        chunkRepository.deleteByDocumentId(id);
        documentRepository.delete(document);
    }

    // ---------------- helpers ----------------

    private int countWords(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        return text.trim().split("\\s+").length;
    }

    // simple keyword extraction: most frequent meaningful words
    private String extractKeywords(String text, int limit) {
        if (text == null || text.isBlank()) {
            return "";
        }
        Map<String, Integer> frequency = new HashMap<>();
        for (String word : text.toLowerCase().split("[^a-z]+")) {
            if (word.length() > 3 && !STOP_WORDS.contains(word)) {
                frequency.merge(word, 1, Integer::sum);
            }
        }
        return frequency.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.joining(", "));
    }
}
