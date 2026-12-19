package com.example.productsearch.controller;

import com.example.productsearch.entity.Product;
import com.example.productsearch.service.ProductSearchService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductSearchController {

    private final ProductSearchService service;

    public ProductSearchController(ProductSearchService service) {
        this.service = service;
    }

    // Request bodies kept as small records so no extra dto package is needed
    public record TextRequest(String text) {}

    public record SimilarityRequest(String textA, String textB) {}

    @PostMapping
    public Product add(@RequestBody Product product) {
        return service.addProduct(product);
    }

    @PostMapping("/bulk")
    public List<Product> addBulk(@RequestBody List<Product> products) {
        return service.addProducts(products);
    }

    @GetMapping
    public List<Product> all() {
        return service.getAll();
    }

    @GetMapping("/search/semantic")
    public List<ProductSearchService.SearchResult> semantic(@RequestParam String query,
                                                            @RequestParam(defaultValue = "3") int topK) {
        return service.semanticSearch(query, topK);
    }

    @GetMapping("/search/keyword")
    public List<Product> keyword(@RequestParam String q) {
        return service.keywordSearch(q);
    }

    @PostMapping("/embed")
    public Map<String, Object> embed(@RequestBody TextRequest request) {
        return service.describeEmbedding(request.text());
    }

    @PostMapping("/similarity")
    public Map<String, Object> similarity(@RequestBody SimilarityRequest request) {
        return service.similarity(request.textA(), request.textB());
    }
}
