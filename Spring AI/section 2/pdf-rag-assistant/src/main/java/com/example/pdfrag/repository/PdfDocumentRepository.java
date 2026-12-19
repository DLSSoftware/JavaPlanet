package com.example.pdfrag.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.pdfrag.entity.PdfDocument;

public interface PdfDocumentRepository extends JpaRepository<PdfDocument, Long> {
}
