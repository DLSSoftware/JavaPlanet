package com.example.responsibleai.controller;

import com.example.responsibleai.entity.TrustedFact;
import com.example.responsibleai.service.FactService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/facts")
public class FactController {

    private final FactService factService;

    public FactController(FactService factService) {
        this.factService = factService;
    }

    @GetMapping
    public List<TrustedFact> list() {
        return factService.findAll();
    }

    @PostMapping
    public ResponseEntity<TrustedFact> create(@RequestBody TrustedFact fact) {
        return ResponseEntity.status(HttpStatus.CREATED).body(factService.create(fact));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        factService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
