package com.taskflow.common.exception;

// Maps to HTTP 404 in Phase 7.
public class ResourceNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
