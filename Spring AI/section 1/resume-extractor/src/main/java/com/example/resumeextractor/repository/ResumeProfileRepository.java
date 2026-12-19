package com.example.resumeextractor.repository;

import com.example.resumeextractor.entity.ResumeProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResumeProfileRepository extends JpaRepository<ResumeProfile, Long> {

    List<ResumeProfile> findBySkillsContainingIgnoreCase(String skill);
}
