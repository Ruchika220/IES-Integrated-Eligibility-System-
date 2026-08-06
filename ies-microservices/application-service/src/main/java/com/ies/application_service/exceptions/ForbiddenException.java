package com.ies.application_service.exceptions;

/**
 * Exception thrown when access to a requested resource or operation is forbidden.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public class ForbiddenException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new {@link ForbiddenException} with the specified detail message.
     *
     * @param message the detail message
     */
    public ForbiddenException(String message) {
        super(message);
    }
}