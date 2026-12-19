package com.example.imagegen.repository;

import com.example.imagegen.entity.GeneratedAsset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GeneratedAssetRepository extends JpaRepository<GeneratedAsset, Long> {

    List<GeneratedAsset> findTop20ByOrderByCreatedAtDesc();

    List<GeneratedAsset> findByAssetTypeOrderByCreatedAtDesc(String assetType);

    long countByStatus(String status);

    @Query("select avg(a.latencyMs) from GeneratedAsset a where a.status = 'SUCCESS'")
    Double averageLatency();
}
