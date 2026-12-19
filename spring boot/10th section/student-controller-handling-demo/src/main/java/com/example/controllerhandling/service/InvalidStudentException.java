package com.example.controllerhandling.service;

// Thrown when student data breaks a rule (blank name, bad email, wrong age)
public class InvalidStudentException extends RuntimeException {

    public InvalidStudentException(String message) {
        super(message);
    }
}
