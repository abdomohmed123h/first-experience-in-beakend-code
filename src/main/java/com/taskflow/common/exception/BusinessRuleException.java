package com.taskflow.common.exception;

// Maps to HTTP 409 in Phase 7.
public class BusinessRuleException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BusinessRuleException(String message) {
        super(message);
    }
}
