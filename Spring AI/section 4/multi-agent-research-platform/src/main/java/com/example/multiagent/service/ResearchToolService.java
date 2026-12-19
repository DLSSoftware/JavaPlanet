package com.example.multiagent.service;

import com.example.multiagent.entity.KnowledgeArticle;
import com.example.multiagent.repository.KnowledgeArticleRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

// The researcher agent's tool: searches the knowledge base stored in MySQL
@Service
public class ResearchToolService {

    private final KnowledgeArticleRepository repository;

    public ResearchToolService(KnowledgeArticleRepository repository) {
        this.repository = repository;
    }

    @Tool(name = "search_knowledge_base",
          description = "Searches the knowledge base for articles about a topic. Use short keywords such as 'solar', 'battery' or 'privacy'. Returns matching articles")
    public Object searchKnowledgeBase(
            @ToolParam(description = "One or more keywords to search for") String keywords) {
        Map<Long, KnowledgeArticle> found = new LinkedHashMap<>();
        if (keywords != null) {
            for (String word : keywords.split("[\\s,]+")) {
                if (word.length() < 4) {
                    continue;
                }
                List<KnowledgeArticle> matches = repository
                        .findByTitleContainingIgnoreCaseOrContentContainingIgnoreCaseOrTopicContainingIgnoreCase(word, word, word);
                for (KnowledgeArticle article : matches) {
                    found.put(article.getId(), article);
                }
            }
        }
        if (found.isEmpty()) {
            return "No articles found for: " + keywords;
        }
        List<Map<String, String>> result = new ArrayList<>();
        for (KnowledgeArticle article : found.values()) {
            Map<String, String> row = new LinkedHashMap<>();
            row.put("topic", article.getTopic());
            row.put("title", article.getTitle());
            row.put("content", article.getContent());
            result.add(row);
            if (result.size() == 6) {
                break;
            }
        }
        return result;
    }

    public List<KnowledgeArticle> listArticles() {
        return repository.findAll();
    }

    public KnowledgeArticle addArticle(KnowledgeArticle article) {
        if (article.getTitle() == null || article.getTitle().isBlank()
                || article.getContent() == null || article.getContent().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "title and content are required");
        }
        article.setId(null);
        return repository.save(article);
    }

    // Sample knowledge base used for the demonstration
    public void seedKnowledge() {
        if (repository.count() > 0) {
            return;
        }
        add("Electric Vehicles", "Electric Vehicle Basics",
                "Electric vehicles use battery packs and electric motors instead of petrol or diesel engines. They produce no tailpipe emissions and have fewer moving parts, which usually lowers maintenance needs. Range and charging time are the main concerns for buyers.");
        add("Electric Vehicles", "EV Charging Infrastructure",
                "Adoption depends on the availability of public charging. Fast chargers can add useful range in a short time, while home charging is slower but cheaper. Gaps in charging networks, especially outside large cities, slow adoption.");
        add("Electric Vehicles", "EV Costs and Battery Technology",
                "The battery pack is the most expensive part of an electric vehicle. Battery costs have fallen over the past decade, which is narrowing the price gap with petrol cars. Battery recycling and replacement cost remain open concerns.");
        add("Renewable Energy", "Solar and Wind Power",
                "Solar and wind generate electricity without burning fuel. Their costs have dropped sharply over the past decade, making them competitive with conventional power in many regions. Output changes with sun and wind conditions.");
        add("Renewable Energy", "Energy Storage and Grid Integration",
                "Because solar and wind output varies, batteries and other storage plus grid upgrades are needed to balance supply and demand. Storage cost and grid capacity are key challenges.");
        add("Renewable Energy", "Renewable Energy Policy",
                "Governments support renewable energy with auctions, tax benefits and renewable purchase targets. Policy stability and land availability affect how quickly projects are built.");
        add("AI in Healthcare", "AI in Medical Imaging",
                "AI models can help radiologists find patterns in X-rays, CT scans and MRI images, and can prioritise urgent cases. Results still need validation and review by clinicians.");
        add("AI in Healthcare", "AI for Hospital Operations",
                "Hospitals use AI for appointment scheduling, clinical documentation and predicting patient demand. This reduces administrative work and helps plan staff and beds.");
        add("AI in Healthcare", "Risks of AI in Healthcare",
                "Main concerns are patient data privacy, bias in training data, lack of explainability and regulatory approval. Human oversight remains essential for clinical decisions.");
    }

    private void add(String topic, String title, String content) {
        KnowledgeArticle article = new KnowledgeArticle();
        article.setTopic(topic);
        article.setTitle(title);
        article.setContent(content);
        repository.save(article);
    }
}
