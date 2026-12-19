package com.example.query.repository;

import com.example.query.entity.ProductView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductViewRepository extends JpaRepository<ProductView, Long> {

    List<ProductView> findByCategory(String category);

    List<ProductView> findByNameContainingIgnoreCase(String name);

    List<ProductView> findByAvailability(String availability);
}
