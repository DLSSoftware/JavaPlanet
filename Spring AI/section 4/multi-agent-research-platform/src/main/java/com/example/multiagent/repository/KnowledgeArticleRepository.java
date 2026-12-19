package com.example.multiagent.repository;

import com.example.multiagent.entity.KnowledgeArticle;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KnowledgeArticleRepository extends JpaRepository<KnowledgeArticle, Long> {

    List<KnowledgeArticle> findByTitleContainingIgnoreCaseOrContentContainingIgnoreCaseOrTopicContainingIgnoreCase(
            String title, String content, String topic);
}
