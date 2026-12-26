package com.finwell.exception;

/**
 * Thrown when attempting to create a resource that violates uniqueness (maps to HTTP 409).
 */
public class DuplicateResourceException extends FinWellException {

    private static final long serialVersionUID = 1L;

    public DuplicateResourceException(String message) {
        super("DUPLICATE_RESOURCE", message);
    }

    public DuplicateResourceException(String errorCode, String message) {
        super(errorCode, message);
    }
}
