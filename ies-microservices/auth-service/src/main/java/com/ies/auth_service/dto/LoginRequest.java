package com.ies.auth_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object capturing credentials submitted during a login session handshake.
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 7]
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginRequest {

	/**
	 * The user identification email address. Must conform to structural email standards.
	 */
	@NotBlank(message = "Email is required")
	@Email(message = "Invalid email format")
	private String email;

	/**
	 * The plain-text password supplied to challenge the authentication context.
	 */
	@NotBlank(message = "Password is required")
	private String password;

}