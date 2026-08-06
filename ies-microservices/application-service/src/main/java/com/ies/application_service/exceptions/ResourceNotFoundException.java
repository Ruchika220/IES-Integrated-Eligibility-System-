package com.ies.application_service.exceptions;

/**
 * Custom runtime exception thrown when a requested database or domain resource cannot be located.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public class ResourceNotFoundException extends RuntimeException {

    private static final long serialVersionUID = -298752548044371468L;

    /**
     * Constructs a new resource not found exception with the specified detail message.
     *
     * @param message the detail message describing the missing resource
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}