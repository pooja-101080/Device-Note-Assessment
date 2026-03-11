package com.assessment.devicenotes.exception;

/**
 * Thrown when a required header (e.g. X-User) is missing from the request.
 */
public class MissingHeaderException extends RuntimeException {

    public MissingHeaderException(String message) {
        super(message);
    }
}
