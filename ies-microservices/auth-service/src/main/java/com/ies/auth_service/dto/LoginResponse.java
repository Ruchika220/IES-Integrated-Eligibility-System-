package com.ies.auth_service.dto;

import java.util.UUID;

import com.ies.auth_service.enums.Role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object returned upon successful credential verification.
 * <p>
 * Wraps essential identity traits along with the bearer access token needed 
 * to authorize subsequent requests.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 8]
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

	/**
	 * The unique internal database system identifier for the user profile.
	 */
	private UUID id;

	/**
	 * The user's name value stored within the platform profile context.
	 */
	private String name;

	/**
	 * The primary email address assigned to this user profile.
	 */
	private String email;

	/**
	 * The core application role assigned to this profile, managing high-level privileges.
	 */
	private Role role;

	/**
	 * The active JWT or security bearer token string used to establish application context.
	 */
	private String accessToken;

}