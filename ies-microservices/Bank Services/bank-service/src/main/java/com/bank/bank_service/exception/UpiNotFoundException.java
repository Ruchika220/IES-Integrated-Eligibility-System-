package com.bank.bank_service.exception;

/**
 * Custom runtime exception thrown when a specified UPI account or ID cannot be found[cite: 34].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
public class UpiNotFoundException extends RuntimeException {

    private static final long serialVersionUID = -8380019332799019574L;

	/**
	 * Constructs a new UpiNotFoundException with the specified detail message[cite: 34].
	 *
	 * @param message the detail message[cite: 34]
	 */
	public UpiNotFoundException(String message) {
        super(message);
    }
}