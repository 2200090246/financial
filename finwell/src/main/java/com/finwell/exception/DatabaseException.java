package com.finwell.exception;

/**
 * Wraps low-level JDBC/PostgreSQL {@code SQLException} errors (maps to HTTP 500).
 */
public class DatabaseException extends FinWellException {

    private static final long serialVersionUID = 1L;

    public DatabaseException(String message, Throwable cause) {
        super("DB_ERROR", message, cause);
    }
}
