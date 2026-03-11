package com.assessment.devicenotes.exception;

/**
 * Thrown when business-level validation fails in the service layer.
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
