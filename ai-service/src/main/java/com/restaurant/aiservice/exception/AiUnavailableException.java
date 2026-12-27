package com.restaurant.aiservice.exception;

public class AiUnavailableException extends RuntimeException {
    public AiUnavailableException(String message) { super(message); }
}