package com.example.oauth2demo.repository;

import com.example.oauth2demo.entity.ProtectedResource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ProtectedResourceRepository extends JpaRepository<ProtectedResource, Long> {
    List<ProtectedResource> findByOwnerUsernameAndScopeIn(String ownerUsername, Collection<String> scopes);
}
