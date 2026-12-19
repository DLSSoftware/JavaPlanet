package com.example.pdfrag.service;

import java.io.File;
import java.io.IOException;
import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.pdfrag.entity.PdfDocument;
import com.example.pdfrag.repository.PdfDocumentRepository;

@Service
public class DocumentService {

    private final PdfDocumentRepository documentRepository;
    private final SimpleVectorStore vectorStore;
    private final String vectorFile;

    public DocumentService(PdfDocumentRepository documentRepository,
                           SimpleVectorStore vectorStore,
                           @Value("${app.vector-store-file}") String vectorFile) {
        this.documentRepository = documentRepository;
        this.vectorStore = vectorStore;
        this.vectorFile = vectorFile;
    }

    // ETL pipeline: Read PDF -> Split into chunks -> Embed + store in vector store
    public PdfDocument ingest(MultipartFile file) throws IOException {
        PdfDocument saved = documentRepository.save(new PdfDocument(file.getOriginalFilename()));

        // 1. Read: one Document per PDF page
        PagePdfDocumentReader reader = new PagePdfDocumentReader(new ByteArrayResource(file.getBytes()));
        List<Document> pages = reader.get();

        // 2. Transform: split pages into smaller token-based chunks
        List<Document> chunks = new TokenTextSplitter().apply(pages);

        // 3. Tag each chunk with the document id so we can search only inside one PDF
        for (Document chunk : chunks) {
            chunk.getMetadata().put("documentId", String.valueOf(saved.getId()));
            chunk.getMetadata().put("fileName", String.valueOf(file.getOriginalFilename()));
        }

        // 4. Load: embeddings are created by the EmbeddingModel and stored
        vectorStore.add(chunks);
        vectorStore.save(new File(vectorFile));

        saved.setTotalPages(pages.size());
        saved.setChunkCount(chunks.size());
        return documentRepository.save(saved);
    }

    public List<PdfDocument> findAll() {
        return documentRepository.findAll();
    }
}
