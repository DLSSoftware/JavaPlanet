package com.example.productapi.service;

// Thrown when a record does not exist  ->  404 Not Found
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
