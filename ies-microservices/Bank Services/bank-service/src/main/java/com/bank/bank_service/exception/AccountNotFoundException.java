package com.bank.bank_service.exception;

/**
 * Custom runtime exception thrown when a requested bank account cannot be found[cite: 31].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
public class AccountNotFoundException
        extends RuntimeException {

	private static final long serialVersionUID = 8726794589706279584L;

	/**
	 * Constructs a new AccountNotFoundException with the specified detail message[cite: 31].
	 *
	 * @param message the detail message[cite: 31]
	 */
	public AccountNotFoundException(String message) {
        super(message);
    }
}