package com.bank.bank_service.exception;

/**
 * Custom runtime exception thrown when attempting to register a UPI ID that already exists[cite: 33].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
public class UpiAlreadyExistsException extends RuntimeException {

    private static final long serialVersionUID = 3954269009975067091L;

	/**
	 * Constructs a new UpiAlreadyExistsException with the specified detail message[cite: 33].
	 *
	 * @param message the detail message[cite: 33]
	 */
	public UpiAlreadyExistsException(String message) {
        super(message);
    }
}