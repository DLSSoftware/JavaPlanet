package com.example.agentic.service;

import com.example.agentic.entity.KnowledgeArticle;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

// Tools used by the Knowledge Agent (read only)
@Component
public class KnowledgeTools {

    private final KnowledgeService knowledgeService;
    private final ToolUsageTracker tracker;

    public KnowledgeTools(KnowledgeService knowledgeService, ToolUsageTracker tracker) {
        this.knowledgeService = knowledgeService;
        this.tracker = tracker;
    }

    @Tool(description = "Search the company knowledge base for policies and guides. "
            + "Pass one or two important keywords such as leave, vpn, expense or laptop.")
    public String searchKnowledgeBase(
            @ToolParam(description = "one or two keywords to search for") String keywords) {
        tracker.add("searchKnowledgeBase");
        List<KnowledgeArticle> articles = knowledgeService.search(keywords);
        if (articles.isEmpty()) {
            return "No matching articles found.";
        }
        StringBuilder text = new StringBuilder();
        for (KnowledgeArticle article : articles) {
            text.append("Title: ").append(article.getTitle())
                    .append(" | Category: ").append(article.getCategory())
                    .append(" | Content: ").append(article.getContent())
                    .append("\n");
        }
        return text.toString();
    }
}
