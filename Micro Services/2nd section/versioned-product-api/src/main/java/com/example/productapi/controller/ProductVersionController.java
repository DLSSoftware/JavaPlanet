package com.example.productapi.controller;

import com.example.productapi.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// One URL, version chosen by the client through:
//   1. custom header      ->  X-API-VERSION: 2
//   2. request parameter  ->  ?version=2
//   3. media type         ->  Accept: application/vnd.example.product-v2+json
// If nothing is sent, version 1 is used.
@RestController
@RequestMapping("/api/products")
public class ProductVersionController {

    private final ProductService productService;

    public ProductVersionController(ProductService productService) {
        this.productService = productService;
    }

    // GET /api/products/{id}
    @GetMapping("/{id}")
    public Map<String, Object> getProductById(
            @PathVariable Long id,
            @RequestHeader(value = "X-API-VERSION", required = false) String headerVersion,
            @RequestParam(value = "version", required = false) String paramVersion,
            @RequestHeader(value = "Accept", defaultValue = "*/*") String accept) {

        String version = resolveVersion(headerVersion, paramVersion, accept);
        return productService.toVersionedResponse(productService.getProductById(id), version);
    }

    private String resolveVersion(String headerVersion, String paramVersion, String accept) {
        if (headerVersion != null && !headerVersion.isBlank()) {
            return headerVersion.trim();
        }
        if (paramVersion != null && !paramVersion.isBlank()) {
            return paramVersion.trim();
        }
        if (accept.contains("product-v2")) {
            return "2";
        }
        if (accept.contains("product-v1")) {
            return "1";
        }
        return "1";   // default version
    }
}
