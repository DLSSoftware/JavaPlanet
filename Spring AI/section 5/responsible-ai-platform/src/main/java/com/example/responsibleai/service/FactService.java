package com.example.responsibleai.service;

import com.example.responsibleai.entity.TrustedFact;
import com.example.responsibleai.repository.TrustedFactRepository;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FactService {

    private static final Set<String> STOP_WORDS = Set.of(
            "what", "does", "have", "this", "that", "with", "from", "your", "about", "much", "many",
            "which", "when", "where", "tell", "please", "there", "their", "will", "can", "are");

    private final TrustedFactRepository factRepository;

    public FactService(TrustedFactRepository factRepository) {
        this.factRepository = factRepository;
    }

    public List<TrustedFact> findAll() {
        return factRepository.findAll();
    }

    public TrustedFact create(TrustedFact fact) {
        if (fact.getTopic() == null || fact.getTopic().isBlank()
                || fact.getStatement() == null || fact.getStatement().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "topic and statement are required");
        }
        fact.setId(null);
        return factRepository.save(fact);
    }

    public void delete(Long id) {
        if (!factRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Fact not found: " + id);
        }
        factRepository.deleteById(id);
    }

    /** Simple keyword retrieval of the trusted facts related to the question. */
    public List<TrustedFact> findRelevant(String question) {
        Set<String> words = Arrays.stream(question.toLowerCase().split("\\W+"))
                .filter(w -> w.length() > 3 && !STOP_WORDS.contains(w))
                .collect(Collectors.toSet());
        return factRepository.findAll().stream()
                .filter(f -> {
                    String text = (f.getTopic() + " " + f.getStatement()).toLowerCase();
                    return words.stream().anyMatch(text::contains);
                })
                .collect(Collectors.toList());
    }
}
