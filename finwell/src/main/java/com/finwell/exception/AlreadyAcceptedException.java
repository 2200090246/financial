package com.finwell.exception;

/**
 * Thrown when an advisor tries to accept a consultation request already claimed by another advisor (maps to HTTP 409).
 */
public class AlreadyAcceptedException extends FinWellException {

    private static final long serialVersionUID = 1L;

    public AlreadyAcceptedException(String message) {
        super("ALREADY_ACCEPTED", message);
    }
}
