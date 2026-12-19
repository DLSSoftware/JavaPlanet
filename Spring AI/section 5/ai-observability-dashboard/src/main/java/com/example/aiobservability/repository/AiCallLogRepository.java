package com.example.aiobservability.repository;

import com.example.aiobservability.entity.AiCallLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AiCallLogRepository extends JpaRepository<AiCallLog, Long> {

    long countByStatus(String status);

    List<AiCallLog> findTop10ByOrderByCreatedAtDesc();

    List<AiCallLog> findTop5ByStatusOrderByLatencyMsDesc(String status);

    List<AiCallLog> findByStatusOrderByCreatedAtDesc(String status);

    @Query("select avg(l.latencyMs) from AiCallLog l where l.status = 'SUCCESS'")
    Double averageLatency();

    @Query("select max(l.latencyMs) from AiCallLog l where l.status = 'SUCCESS'")
    Long maxLatency();

    @Query("select sum(l.inputTokens) from AiCallLog l")
    Long totalInputTokens();

    @Query("select sum(l.outputTokens) from AiCallLog l")
    Long totalOutputTokens();

    @Query("select sum(l.totalTokens) from AiCallLog l")
    Long totalTokens();

    @Query("select l.latencyMs from AiCallLog l where l.status = 'SUCCESS' order by l.latencyMs asc")
    List<Long> successLatencies();

    @Query("select l.modelName, count(l), sum(l.totalTokens), avg(l.latencyMs) "
            + "from AiCallLog l where l.status = 'SUCCESS' group by l.modelName")
    List<Object[]> modelStatistics();
}
