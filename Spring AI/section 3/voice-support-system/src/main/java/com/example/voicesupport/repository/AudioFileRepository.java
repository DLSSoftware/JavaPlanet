package com.example.voicesupport.repository;

import com.example.voicesupport.entity.AudioFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AudioFileRepository extends JpaRepository<AudioFile, Long> {

    Optional<AudioFile> findByInteractionIdAndKind(Long interactionId, String kind);
}
