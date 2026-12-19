package com.example.aievaluation.repository;

import com.example.aievaluation.entity.EvaluationRun;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvaluationRunRepository extends JpaRepository<EvaluationRun, Long> {

    List<EvaluationRun> findAllByOrderByIdDesc();

    Optional<EvaluationRun> findFirstByScopeAndIdLessThanOrderByIdDesc(String scope, Long id);
}
