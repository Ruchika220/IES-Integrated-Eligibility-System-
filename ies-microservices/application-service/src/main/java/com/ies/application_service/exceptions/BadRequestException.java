package com.ies.application_service.exceptions;

/**
 * Custom runtime exception thrown when an invalid request or syntax payload is processed.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public class BadRequestException extends RuntimeException {

    private static final long serialVersionUID = 2863343499006931940L;

    /**
     * Constructs a new bad request exception with the specified detail message.
     *
     * @param message the detail message describing the error reason
     */
    public BadRequestException(String message) {
        super(message);
    }
}