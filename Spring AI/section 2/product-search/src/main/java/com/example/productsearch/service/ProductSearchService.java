package com.example.productsearch.service;

import com.example.productsearch.entity.Product;
import com.example.productsearch.repository.ProductRepository;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class ProductSearchService {

    // What the search API returns (the raw embedding is not exposed)
    public record SearchResult(Long id, String name, String category, Double price,
                               String description, double score) {}

    private final EmbeddingModel embeddingModel;
    private final ProductRepository repository;

    public ProductSearchService(EmbeddingModel embeddingModel, ProductRepository repository) {
        this.embeddingModel = embeddingModel;
        this.repository = repository;
    }

    // Convert one product into a vector and save it
    public Product addProduct(Product product) {
        float[] vector = embeddingModel.embed(textOf(product));
        product.setEmbedding(toText(vector));
        return repository.save(product);
    }

    // Convert many products with one embedding request (faster and cheaper)
    public List<Product> addProducts(List<Product> products) {
        List<String> texts = products.stream().map(this::textOf).toList();
        List<float[]> vectors = embeddingModel.embed(texts);
        for (int i = 0; i < products.size(); i++) {
            products.get(i).setEmbedding(toText(vectors.get(i)));
        }
        return repository.saveAll(products);
    }

    // Semantic search: embed the query, compare with every product vector, return the closest ones
    public List<SearchResult> semanticSearch(String query, int topK) {
        float[] queryVector = embeddingModel.embed(query);

        List<SearchResult> results = new ArrayList<>();
        for (Product p : repository.findAll()) {
            if (p.getEmbedding() == null) {
                continue;
            }
            double score = cosine(queryVector, toVector(p.getEmbedding()));
            results.add(new SearchResult(p.getId(), p.getName(), p.getCategory(),
                    p.getPrice(), p.getDescription(), score));
        }
        return results.stream()
                .sorted(Comparator.comparingDouble(SearchResult::score).reversed())
                .limit(topK)
                .toList();
    }

    // Normal keyword search, to show how it differs from semantic search
    public List<Product> keywordSearch(String keyword) {
        return repository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword);
    }

    // Learning helper: how similar are two texts?
    public Map<String, Object> similarity(String textA, String textB) {
        List<float[]> vectors = embeddingModel.embed(List.of(textA, textB));
        return Map.of("textA", textA, "textB", textB, "similarity", cosine(vectors.get(0), vectors.get(1)));
    }

    // Learning helper: what does an embedding look like?
    public Map<String, Object> describeEmbedding(String text) {
        float[] vector = embeddingModel.embed(text);
        List<Float> preview = new ArrayList<>();
        for (int i = 0; i < 5 && i < vector.length; i++) {
            preview.add(vector[i]);
        }
        return Map.of("text", text, "dimensions", vector.length, "firstFiveValues", preview);
    }

    public List<Product> getAll() {
        return repository.findAll();
    }

    private String textOf(Product p) {
        return p.getName() + ". " + p.getDescription() + ". Category: " + p.getCategory();
    }

    private String toText(float[] vector) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < vector.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(vector[i]);
        }
        return sb.toString();
    }

    private float[] toVector(String text) {
        String[] parts = text.split(",");
        float[] vector = new float[parts.length];
        for (int i = 0; i < parts.length; i++) {
            vector[i] = Float.parseFloat(parts[i]);
        }
        return vector;
    }

    // Cosine similarity: 1.0 = same meaning, near 0 = unrelated
    private double cosine(float[] a, float[] b) {
        double dot = 0, normA = 0, normB = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
