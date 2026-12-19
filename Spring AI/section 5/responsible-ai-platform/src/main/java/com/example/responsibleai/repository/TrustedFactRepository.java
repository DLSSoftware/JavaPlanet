package com.example.responsibleai.repository;

import com.example.responsibleai.entity.TrustedFact;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrustedFactRepository extends JpaRepository<TrustedFact, Long> {
}
