package com.example.nl2sql.controller;

import com.example.nl2sql.dto.AskRequest;
import com.example.nl2sql.dto.AskResponse;
import com.example.nl2sql.service.Nl2SqlService;
import com.example.nl2sql.service.SchemaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class QueryController {

    private final Nl2SqlService service;
    private final SchemaService schemaService;

    public QueryController(Nl2SqlService service, SchemaService schemaService) {
        this.service = service;
        this.schemaService = schemaService;
    }

    /** Question -> SQL -> safe execution -> rows (and optional summary). */
    @PostMapping("/ask")
    public AskResponse ask(@RequestBody AskRequest request) {
        return service.ask(request.question(), Boolean.TRUE.equals(request.summarize()), true);
    }

    /** Only generates and validates the SQL, nothing is executed. */
    @PostMapping("/ask/preview")
    public AskResponse preview(@RequestBody AskRequest request) {
        return service.ask(request.question(), false, false);
    }

    /** Shows the schema text that is injected into the prompt. */
    @GetMapping("/schema")
    public Map<String, Object> schema() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("allowedTables", schemaService.allowedTables());
        body.put("schema", schemaService.schemaText());
        body.put("businessNotes", schemaService.businessNotes());
        return body;
    }

    /** Reads the schema again (use after the database structure changes). */
    @PostMapping("/schema/refresh")
    public Map<String, String> refresh() {
        schemaService.refresh();
        return Map.of("status", "schema cache cleared");
    }

    @GetMapping("/history")
    public List<Map<String, Object>> history() {
        return service.history();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
    }
}
