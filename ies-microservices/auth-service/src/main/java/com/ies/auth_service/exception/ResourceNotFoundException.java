package com.ies.auth_service.exception;

/**
 * Exception thrown when a query fails to match a specified system record using the 
 * provided identifiers or search criteria.
 * <p>
 * This maps to an HTTP 404 Not Found status code in the API layer.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 23]
 */
public class ResourceNotFoundException extends RuntimeException {

	private static final long serialVersionUID = -298752548044371468L;

	/**
	 * Constructs a new ResourceNotFoundException with a targeted descriptive reason.
	 *
	 * @param message the exception detail message identifying the missing entity target[cite: 23]
	 */
	public ResourceNotFoundException(String message) {
		super(message);
	}

}