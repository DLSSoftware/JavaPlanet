package com.example.secureai.repository;

import com.example.secureai.entity.KnowledgeDocument;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KnowledgeDocumentRepository extends JpaRepository<KnowledgeDocument, Long> {

    List<KnowledgeDocument> findByRequiredRoleIn(Collection<String> roles);
}
