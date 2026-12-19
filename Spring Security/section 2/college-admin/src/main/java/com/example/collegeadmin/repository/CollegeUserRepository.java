package com.example.collegeadmin.repository;

import com.example.collegeadmin.entity.CollegeUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CollegeUserRepository extends JpaRepository<CollegeUser, Long> {

    Optional<CollegeUser> findByUsername(String username);

    boolean existsByUsername(String username);
}
