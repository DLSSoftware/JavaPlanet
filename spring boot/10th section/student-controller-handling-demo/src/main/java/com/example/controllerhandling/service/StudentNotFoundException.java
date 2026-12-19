package com.example.controllerhandling.service;

// Thrown when a student id does not exist
public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(Long id) {
        super("Student not found with id " + id);
    }
}
