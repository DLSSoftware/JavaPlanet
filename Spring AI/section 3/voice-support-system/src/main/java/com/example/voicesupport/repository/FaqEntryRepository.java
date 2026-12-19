package com.example.voicesupport.repository;

import com.example.voicesupport.entity.FaqEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FaqEntryRepository extends JpaRepository<FaqEntry, Long> {
}
