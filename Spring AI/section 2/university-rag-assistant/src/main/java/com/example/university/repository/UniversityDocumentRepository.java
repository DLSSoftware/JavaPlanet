package com.example.university.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.university.entity.UniversityDocument;

public interface UniversityDocumentRepository extends JpaRepository<UniversityDocument, Long> {

    List<UniversityDocument> findByDocumentType(String documentType);
}
