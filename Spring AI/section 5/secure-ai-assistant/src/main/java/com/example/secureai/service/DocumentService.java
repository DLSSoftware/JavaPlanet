package com.example.secureai.service;

import com.example.secureai.entity.KnowledgeDocument;
import com.example.secureai.repository.KnowledgeDocumentRepository;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DocumentService {

    private final KnowledgeDocumentRepository documentRepository;

    public DocumentService(KnowledgeDocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    /** Roles of documents the logged-in user is allowed to read. */
    public List<String> allowedRoles(Authentication authentication) {
        Set<String> granted = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
        if (granted.contains("ROLE_ADMIN")) {
            return List.of("EMPLOYEE", "MANAGER", "ADMIN");
        }
        if (granted.contains("ROLE_MANAGER")) {
            return List.of("EMPLOYEE", "MANAGER");
        }
        return List.of("EMPLOYEE");
    }

    public List<KnowledgeDocument> listAccessible(Authentication authentication) {
        return documentRepository.findByRequiredRoleIn(allowedRoles(authentication));
    }

    public KnowledgeDocument create(Authentication authentication, KnowledgeDocument request) {
        if (request.getTitle() == null || request.getTitle().isBlank()
                || request.getContent() == null || request.getContent().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title and content are required");
        }
        String role = request.getRequiredRole() == null ? "EMPLOYEE" : request.getRequiredRole().trim().toUpperCase();
        if (!Set.of("EMPLOYEE", "MANAGER", "ADMIN").contains(role)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "requiredRole must be EMPLOYEE, MANAGER or ADMIN");
        }
        if (!allowedRoles(authentication).contains(role)) {
            throw new AccessDeniedException("You cannot create a document above your own role");
        }
        request.setId(null);
        request.setRequiredRole(role);
        return documentRepository.save(request);
    }

    public void delete(Long id) {
        if (!documentRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found: " + id);
        }
        documentRepository.deleteById(id);
    }
}
