package com.example.demo.Exception;

public class IllegalSalaryException extends RuntimeException {
    public IllegalSalaryException(String message) {
        super(message);
    }
}
