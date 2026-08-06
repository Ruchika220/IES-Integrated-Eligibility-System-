package com.ies.auth_service.exception;

/**
 * Exception thrown when an authenticated user attempts to execute workflows or access 
 * target components that cross beyond their specified Role-Based Access Control thresholds.
 * <p>
 * This maps to an HTTP 403 Forbidden status code in the API layer.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 21]
 */
public class ForbiddenException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a new ForbiddenException with a targeted descriptive reason.
	 *
	 * @param message the contextual detail outlining the missing security clearance parameters[cite: 21]
	 */
	public ForbiddenException(String message) {
		super(message);
	}

}