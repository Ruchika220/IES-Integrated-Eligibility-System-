package com.ies.auth_service.dto;

import lombok.Data;

/**
 * Data Transfer Object representing the registration payload for a public citizen.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Data
public class CitizenUserRequest {

	/**
	 * The full name of the citizen.
	 */
	private String name;

	/**
	 * The email address used for authentication.
	 */
	private String email;

	/**
	 * The raw password selected by the citizen.
	 */
	private String password;

	/**
	 * The primary contact phone number.
	 */
	private String phoneNumber;

}