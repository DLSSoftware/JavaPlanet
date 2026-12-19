package com.example.ssoserver.repository;

import com.example.ssoserver.entity.UniversityUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UniversityUserRepository extends JpaRepository<UniversityUser, Long> {
    Optional<UniversityUser> findByUsername(String username);
}
