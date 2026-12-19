package com.example.orderservice.service;

// Thrown when one step of the saga (reserve stock or take payment) fails
public class SagaStepException extends RuntimeException {

    public SagaStepException(String message) {
        super(message);
    }
}
