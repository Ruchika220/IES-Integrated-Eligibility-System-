package com.ies.auth_service.exception;

/**
 * Exception thrown when a client request contains invalid arguments, malformed syntax, 
 * or fails baseline functional prerequisites.
 * <p>
 * This maps to an HTTP 400 Bad Request status code in the API layer.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 19]
 */
public class BadRequestException extends RuntimeException {

	private static final long serialVersionUID = 2863343499006931940L;

	/**
	 * Constructs a new BadRequestException with a targeted descriptive reason.
	 *
	 * @param message the contextual error description detailing the failed validation[cite: 19]
	 */
	public BadRequestException(String message) {
		super(message);
	}

}