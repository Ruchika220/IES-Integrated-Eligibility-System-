package com.ies.application_service.exceptions;

/**
 * Custom runtime exception thrown when attempting to create a resource 
 * that already exists within the system database constraints.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public class DuplicateResourceException extends RuntimeException {

    private static final long serialVersionUID = 8580528734136083840L;

    /**
     * Constructs a new duplicate resource exception with the specified detail message.
     *
     * @param message the detail message describing the conflict reason
     */
    public DuplicateResourceException(String message) {
        super(message);
    }
}