package com.devconnect.DevConnect.exception;

/**
 * Thrown when a requested Developer, Project, or Skill record does not exist.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
