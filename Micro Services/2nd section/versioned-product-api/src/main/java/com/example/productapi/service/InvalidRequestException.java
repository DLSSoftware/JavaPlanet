package com.example.productapi.service;

// Thrown for business-rule violations (bad stock change, unsupported version, ...)  ->  400 Bad Request
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
