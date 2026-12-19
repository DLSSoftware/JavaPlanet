package com.example.multiagent.repository;

import com.example.multiagent.entity.AgentMessage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AgentMessageRepository extends JpaRepository<AgentMessage, Long> {

    List<AgentMessage> findByJobIdOrderBySequenceNoAsc(Long jobId);

    int countByJobId(Long jobId);
}
