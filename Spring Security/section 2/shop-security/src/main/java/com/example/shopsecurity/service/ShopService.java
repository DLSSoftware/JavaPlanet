package com.example.shopsecurity.service;

import com.example.shopsecurity.entity.Product;
import com.example.shopsecurity.entity.ShopOrder;
import com.example.shopsecurity.repository.ProductRepository;
import com.example.shopsecurity.repository.ShopOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ShopService {

    private final ProductRepository productRepository;
    private final ShopOrderRepository orderRepository;

    public ShopService(ProductRepository productRepository, ShopOrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    public List<Product> getProducts() {
        return productRepository.findAll();
    }

    public Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Product not found: " + id));
    }

    public Product addProduct(Product product) {
        return productRepository.save(product);
    }

    @Transactional
    public ShopOrder placeOrder(String username, Integer productId, Integer quantity) {
        if (productId == null || quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("productId and a quantity greater than zero are required");
        }
        Product product = getProduct(productId.longValue());
        if (product.getStock() < quantity) {
            throw new IllegalArgumentException("Only " + product.getStock() + " item(s) in stock");
        }
        product.setStock(product.getStock() - quantity);
        productRepository.save(product);

        BigDecimal total = product.getPrice().multiply(BigDecimal.valueOf(quantity));
        return orderRepository.save(new ShopOrder(username, product.getName(), quantity, total));
    }

    public List<ShopOrder> getOrdersOf(String username) {
        return orderRepository.findByCustomerUsername(username);
    }

    public List<ShopOrder> getAllOrders() {
        return orderRepository.findAll();
    }

    public void createDefaultProducts() {
        if (productRepository.count() == 0) {
            productRepository.save(new Product("Laptop", new BigDecimal("55000.00"), 10));
            productRepository.save(new Product("Headphones", new BigDecimal("1999.00"), 50));
            productRepository.save(new Product("Smartphone", new BigDecimal("25000.00"), 20));
        }
    }
}
