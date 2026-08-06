package com.ies.auth_service.exception;

/**
 * Exception thrown when an operational sequence attempts to insert or generate an entity 
 * that violates unique value constraints (e.g., replicating an active email handle).
 * <p>
 * This maps to an HTTP 409 Conflict status code in the API layer.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 20]
 */
public class DuplicateResourceException extends RuntimeException {

	private static final long serialVersionUID = 8580528734136083840L;

	/**
	 * Constructs a new DuplicateResourceException with a targeted descriptive reason.
	 *
	 * @param message the error details identifying the conflicting identity attribute[cite: 20]
	 */
	public DuplicateResourceException(String message) {
		super(message);
	}

}