package com.example.globalexception.service;

// Thrown when request data breaks a rule (blank name, bad email, wrong age...)
public class InvalidDataException extends RuntimeException {

    public InvalidDataException(String message) {
        super(message);
    }
}
