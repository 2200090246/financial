package com.finwell.exception;

public class FinWellException extends Exception {

    private static final long serialVersionUID = 1L;

    private String errorCode;

    public FinWellException() {
        super();
        this.errorCode = "GENERAL_ERROR";
    }

    public FinWellException(String message) {
        super(message);
        this.errorCode = "GENERAL_ERROR";
    }

    public FinWellException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public FinWellException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "GENERAL_ERROR";
    }

    public FinWellException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public FinWellException(Throwable cause) {
        super(cause);
        this.errorCode = "GENERAL_ERROR";
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
}
