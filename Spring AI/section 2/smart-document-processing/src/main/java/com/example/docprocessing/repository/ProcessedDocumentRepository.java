package com.example.docprocessing.repository;

import com.example.docprocessing.entity.ProcessedDocument;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedDocumentRepository extends JpaRepository<ProcessedDocument, Long> {
}
