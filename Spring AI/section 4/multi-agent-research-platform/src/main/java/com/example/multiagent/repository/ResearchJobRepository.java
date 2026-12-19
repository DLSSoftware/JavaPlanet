package com.example.multiagent.repository;

import com.example.multiagent.entity.ResearchJob;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ResearchJobRepository extends JpaRepository<ResearchJob, Long> {

    List<ResearchJob> findAllByOrderByIdDesc();
}
