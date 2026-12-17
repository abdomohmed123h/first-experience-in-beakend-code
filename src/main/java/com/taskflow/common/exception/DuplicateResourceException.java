package com.taskflow.common.exception;

// Maps to HTTP 409 in Phase 7.
public class DuplicateResourceException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DuplicateResourceException(String message) {
        super(message);
    }
}
