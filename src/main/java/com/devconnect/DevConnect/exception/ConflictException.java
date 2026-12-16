package com.devconnect.DevConnect.exception;

/**
 * Thrown when an operation violates a uniqueness or duplicate-membership rule.
 */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
