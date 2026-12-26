package com.finwell.exception;

/**
 * Thrown when user input or business validation fails (maps to HTTP 400).
 */
public class ValidationException extends FinWellException {

    private static final long serialVersionUID = 1L;

    public ValidationException(String message) {
        super("VALIDATION_ERROR", message);
    }

    public ValidationException(String message, Throwable cause) {
        super("VALIDATION_ERROR", message, cause);
    }
}
