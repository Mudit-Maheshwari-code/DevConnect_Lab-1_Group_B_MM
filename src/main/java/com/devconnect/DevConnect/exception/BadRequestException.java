package com.devconnect.DevConnect.exception;

/**
 * Thrown when request data violates required field or business constraints.
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
