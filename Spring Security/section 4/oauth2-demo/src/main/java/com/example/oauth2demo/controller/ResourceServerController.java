package com.example.oauth2demo.controller;

import com.example.oauth2demo.entity.ProtectedResource;
import com.example.oauth2demo.service.ResourceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Resource Server endpoints. */
@RestController
public class ResourceServerController {

    private final ResourceService resourceService;

    public ResourceServerController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @PostMapping("/api/resources")
    public ResponseEntity<ProtectedResource> addResource(@RequestBody Map<String, String> body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(resourceService.addResource(body));
    }

    @GetMapping("/api/resources")
    public List<ProtectedResource> getResources(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        return resourceService.getResources(authorization);
    }
}
