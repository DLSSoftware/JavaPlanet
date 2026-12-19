package com.example.voicesupport.repository;

import com.example.voicesupport.entity.VoiceInteraction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VoiceInteractionRepository extends JpaRepository<VoiceInteraction, Long> {

    List<VoiceInteraction> findAllByOrderByIdDesc();

    List<VoiceInteraction> findByCustomerIdOrderByIdDesc(String customerId);
}
