package com.example.controllerhandling.service;

// Thrown when another student already uses the same email
public class DuplicateStudentException extends RuntimeException {

    public DuplicateStudentException(String email) {
        super("A student already exists with email " + email);
    }
}
