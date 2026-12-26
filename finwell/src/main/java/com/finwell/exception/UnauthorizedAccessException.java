package com.finwell.exception;

/**
 * Thrown when a user attempts an action outside their role or assignment (maps to HTTP 403).
 */
public class UnauthorizedAccessException extends FinWellException {

    private static final long serialVersionUID = 1L;

    public UnauthorizedAccessException(String message) {
        super("PERMISSION_DENIED", message);
    }
}
