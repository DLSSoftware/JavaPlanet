package com.example.learningassistant.service;

import com.example.learningassistant.entity.Learner;
import com.example.learningassistant.repository.LearnerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LearnerService {

    private final LearnerRepository learnerRepository;

    public LearnerService(LearnerRepository learnerRepository) {
        this.learnerRepository = learnerRepository;
    }

    public Learner create(Learner learner) {
        return learnerRepository.save(learner);
    }

    public Learner get(Long id) {
        return learnerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Learner not found: " + id));
    }
}
