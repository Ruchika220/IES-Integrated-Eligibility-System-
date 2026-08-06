package com.bank.bank_service.exception;

/**
 * Custom runtime exception thrown when an account lacks sufficient balance for a transaction[cite: 32].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
public class InsufficientBalanceException
        extends RuntimeException {

    private static final long serialVersionUID = 1670922977662146992L;

	/**
	 * Constructs a new InsufficientBalanceException with the specified detail message[cite: 32].
	 *
	 * @param message the detail message[cite: 32]
	 */
	public InsufficientBalanceException(String message) {
        super(message);
    }
}