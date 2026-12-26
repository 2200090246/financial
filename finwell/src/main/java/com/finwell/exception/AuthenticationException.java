package com.finwell.exception;

/**
 * Thrown when authentication fails due to invalid credentials or disabled account (maps to HTTP 401).
 */
public class AuthenticationException extends FinWellException {

    private static final long serialVersionUID = 1L;

    public AuthenticationException(String message) {
        super("AUTH_ERROR", message);
    }

    public AuthenticationException(String errorCode, String message) {
        super(errorCode, message);
    }
}
