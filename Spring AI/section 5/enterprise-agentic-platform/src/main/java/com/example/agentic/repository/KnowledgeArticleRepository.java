package com.example.agentic.repository;

import com.example.agentic.entity.KnowledgeArticle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KnowledgeArticleRepository extends JpaRepository<KnowledgeArticle, Long> {

    @Query("select a from KnowledgeArticle a "
            + "where lower(a.title) like lower(concat('%', :word, '%')) "
            + "or lower(a.content) like lower(concat('%', :word, '%')) "
            + "or lower(a.category) like lower(concat('%', :word, '%'))")
    List<KnowledgeArticle> search(@Param("word") String word);
}
