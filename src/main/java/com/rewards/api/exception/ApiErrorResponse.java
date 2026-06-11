package com.rewards.api.exception;

import java.time.Instant;

/**
 * Standard error response returned by REST exception handling.
 *
 * @param timestamp time when the error response was created
 * @param status HTTP status code
 * @param error HTTP status reason phrase
 * @param message detailed error message
 * @param path request path that failed
 */
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path
) {
}
