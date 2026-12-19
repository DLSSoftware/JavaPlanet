package net.codejava.product_app.controller;

import net.codejava.product_app.entity.Product;
import net.codejava.product_app.repository.ProductRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository repository;

    public ProductController(ProductRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public Product addProduct(
            @RequestBody Product product) {

        return repository.save(product);
    }

    @GetMapping
    public List<Product> getProducts() {

        return repository.findAll();
    }
}