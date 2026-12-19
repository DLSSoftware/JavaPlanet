package com.example.productapi.service;

// Thrown when a record already exists  ->  409 Conflict
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
