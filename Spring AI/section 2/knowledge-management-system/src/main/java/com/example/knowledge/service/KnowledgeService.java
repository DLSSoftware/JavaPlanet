package com.example.knowledge.service;

import com.example.knowledge.entity.KnowledgeArticle;
import com.example.knowledge.repository.KnowledgeArticleRepository;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.mongodb.atlas.MongoDBAtlasVectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.ai.vectorstore.redis.RedisVectorStore;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import redis.clients.jedis.JedisPooled;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class KnowledgeService {

    private static final int DIMENSIONS = 384; // all-MiniLM-L6-v2

    private final KnowledgeArticleRepository repository;
    private final EmbeddingModel embeddingModel;
    private final MongoTemplate mongoTemplate;

    // each vector store is created lazily, the first time it is used
    private final Map<String, VectorStore> stores = new ConcurrentHashMap<>();

    @Value("${app.pgvector.url}")
    private String pgUrl;
    @Value("${app.pgvector.username}")
    private String pgUser;
    @Value("${app.pgvector.password}")
    private String pgPassword;
    @Value("${app.redis.host}")
    private String redisHost;
    @Value("${app.redis.port}")
    private int redisPort;

    public KnowledgeService(KnowledgeArticleRepository repository,
                            EmbeddingModel embeddingModel,
                            MongoTemplate mongoTemplate) {
        this.repository = repository;
        this.embeddingModel = embeddingModel;
        this.mongoTemplate = mongoTemplate;
    }

    // ---------------- Article operations ----------------

    public KnowledgeArticle saveAndIndex(KnowledgeArticle article, String store) {
        article.setId(null);
        article.setIndexedIn("");
        KnowledgeArticle saved = repository.save(article);
        return index(saved.getId(), store);
    }

    public KnowledgeArticle index(Long id, String store) {
        KnowledgeArticle article = find(id);
        String key = normalize(store);

        getStore(key).add(List.of(toDocument(article)));

        Set<String> indexed = new LinkedHashSet<>(indexedStores(article));
        indexed.add(key);
        article.setIndexedIn(String.join(",", indexed));
        return repository.save(article);
    }

    public List<KnowledgeArticle> findAll() {
        return repository.findAll();
    }

    public void delete(Long id) {
        KnowledgeArticle article = find(id);
        for (String store : indexedStores(article)) {
            getStore(store).delete(List.of(documentId(id)));
        }
        repository.delete(article);
    }

    // ---------------- Semantic search ----------------

    public List<Map<String, Object>> search(String store, String query, int topK) {
        List<Document> documents = getStore(normalize(store)).similaritySearch(
                SearchRequest.builder().query(query).topK(topK).build());

        List<Map<String, Object>> results = new ArrayList<>();
        for (Document document : documents) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("score", document.getScore());
            row.put("metadata", document.getMetadata());
            row.put("text", document.getText());
            results.add(row);
        }
        return results;
    }

    // ---------------- Helpers ----------------

    private KnowledgeArticle find(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Article not found: " + id));
    }

    private List<String> indexedStores(KnowledgeArticle article) {
        String value = article.getIndexedIn();
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.asList(value.split(","));
    }

    private String normalize(String store) {
        return store == null ? "pgvector" : store.trim().toLowerCase();
    }

    private String documentId(Long articleId) {
        // PGVector needs a UUID id, so the same UUID is used in all three stores
        return UUID.nameUUIDFromBytes(("article-" + articleId).getBytes(StandardCharsets.UTF_8)).toString();
    }

    private Document toDocument(KnowledgeArticle a) {
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("articleId", a.getId());
        metadata.put("title", a.getTitle());
        metadata.put("category", a.getCategory() == null ? "General" : a.getCategory());
        metadata.put("author", a.getAuthor() == null ? "Unknown" : a.getAuthor());
        return new Document(documentId(a.getId()), a.getTitle() + ". " + a.getContent(), metadata);
    }

    private VectorStore getStore(String name) {
        return stores.computeIfAbsent(name, n -> switch (n) {
            case "pgvector" -> init(buildPgVector());
            case "redis" -> init(buildRedis());
            case "mongodb" -> init(buildMongo());
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "store must be one of: pgvector, redis, mongodb");
        });
    }

    // creates the table / index (the job auto-configuration normally does)
    private <T extends VectorStore> T init(T store) {
        try {
            ((InitializingBean) store).afterPropertiesSet();
        } catch (Exception e) {
            throw new IllegalStateException("Could not initialise vector store", e);
        }
        return store;
    }

    private PgVectorStore buildPgVector() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource(pgUrl, pgUser, pgPassword);
        return PgVectorStore.builder(new JdbcTemplate(dataSource), embeddingModel)
                .dimensions(DIMENSIONS)
                .distanceType(PgVectorStore.PgDistanceType.COSINE_DISTANCE)
                .indexType(PgVectorStore.PgIndexType.HNSW)
                .initializeSchema(true)
                .build();
    }

    private RedisVectorStore buildRedis() {
        return RedisVectorStore.builder(new JedisPooled(redisHost, redisPort), embeddingModel)
                .indexName("knowledge-index")
                .prefix("knowledge:")
                .initializeSchema(true)
                .build();
    }

    private MongoDBAtlasVectorStore buildMongo() {
        return MongoDBAtlasVectorStore.builder(mongoTemplate, embeddingModel)
                .collectionName("knowledge_vectors")
                .vectorIndexName("knowledge_vector_index")
                .initializeSchema(true)
                .build();
    }
}
