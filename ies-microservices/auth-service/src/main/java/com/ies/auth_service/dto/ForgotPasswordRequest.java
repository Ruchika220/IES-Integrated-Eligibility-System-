package com.ies.auth_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Data Transfer Object utilized during the initiation step of password recovery.
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 6]
 */
@Data
public class ForgotPasswordRequest {

	/**
	 * The registered email address mapping to the identity account requiring a reset link.
	 * Must be a non-empty, structurally valid email string.
	 */
	@NotBlank(message = "Email is required")
	@Email(message = "Invalid email format")
	private String email;

}