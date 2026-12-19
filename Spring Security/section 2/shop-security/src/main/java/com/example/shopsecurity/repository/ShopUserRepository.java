package com.example.shopsecurity.repository;

import com.example.shopsecurity.entity.ShopUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShopUserRepository extends JpaRepository<ShopUser, Long> {

    Optional<ShopUser> findByUsername(String username);

    boolean existsByUsername(String username);
}
