package com.ies.auth_service.enums;

/**
 * Enumeration representing the structural lifecycle and runtime operational state 
 * of a user account within the application.
 * <p>
 * Controls whether an authenticated identity principal is granted entry during the 
 * security layer evaluation checks.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 17]
 */
public enum AccountStatus {

	/**
	 * The account is fully authorized and functional. The user can authenticate successfully
	 * and access permitted routes.
	 */
	ACTIVE,

	/**
	 * The account is temporarily deactivated, disabled, or pending initialization approval.
	 * Authentication attempts will be rejected by the security layer.
	 */
	INACTIVE,

	/**
	 * The account has been restricted due to security flags (e.g., consecutive failed login attempts).
	 * Requires administrative intervention or a cooldown period to unlock.
	 */
	LOCKED

}