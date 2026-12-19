package com.example.periodic.repository;

import com.example.periodic.entity.StatusLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StatusLogRepository extends JpaRepository<StatusLog, Long> {

    List<StatusLog> findTop10ByOrderByIdDesc();
}
