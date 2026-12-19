package com.example.globalexception.service;

public class CourseNotFoundException extends RuntimeException {

    public CourseNotFoundException(Long id) {
        super("Course not found with id " + id);
    }
}
