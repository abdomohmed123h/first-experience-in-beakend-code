package com.taskflow.common.exception;

// Maps to HTTP 403 in Phase 7.
public class UnauthorizedOperationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public UnauthorizedOperationException(String message) {
        super(message);
    }
}
