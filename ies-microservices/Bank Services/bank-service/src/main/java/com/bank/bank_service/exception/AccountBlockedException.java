package com.bank.bank_service.exception;

/**
 * Custom runtime exception thrown when an operation is attempted on a blocked bank account[cite: 30].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
public class AccountBlockedException
        extends RuntimeException {

    private static final long serialVersionUID = -6181641570322245156L;

	/**
	 * Constructs a new AccountBlockedException with the specified detail message[cite: 30].
	 *
	 * @param message the detail message[cite: 30]
	 */
	public AccountBlockedException(String message) {
        super(message);
    }
}