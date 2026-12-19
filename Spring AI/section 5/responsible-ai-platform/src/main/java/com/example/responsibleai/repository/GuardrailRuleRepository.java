package com.example.responsibleai.repository;

import com.example.responsibleai.entity.GuardrailRule;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuardrailRuleRepository extends JpaRepository<GuardrailRule, Long> {

    List<GuardrailRule> findByActiveTrue();
}
