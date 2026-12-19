package com.example.advisorassistant.repository;

import com.example.advisorassistant.entity.ValidationRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ValidationRuleRepository extends JpaRepository<ValidationRule, Long> {

    List<ValidationRule> findByActiveTrue();
}
