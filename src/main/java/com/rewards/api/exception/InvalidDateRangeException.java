package com.rewards.api.exception;

/**
 * Indicates that the requested date range is invalid.
 */
public class InvalidDateRangeException extends RuntimeException {

    /**
     * Creates an exception with a validation message.
     *
     * @param message validation failure description
     */
    public InvalidDateRangeException(String message) {
        super(message);
    }
}
