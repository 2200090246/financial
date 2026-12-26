package com.finwell.exception;

/**
 * Thrown when a requested entity (user, consultation, goal, etc.) does not exist (maps to HTTP 404).
 */
public class ResourceNotFoundException extends FinWellException {

    private static final long serialVersionUID = 1L;

    public ResourceNotFoundException(String message) {
        super("NOT_FOUND", message);
    }
}
