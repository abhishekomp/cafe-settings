package com.example.framework;

public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}