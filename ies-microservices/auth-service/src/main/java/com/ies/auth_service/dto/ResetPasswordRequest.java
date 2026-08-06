package com.ies.auth_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Data Transfer Object defining parameters needed to finalize a credential reset execution sequence.
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 10]
 */
@Data
public class ResetPasswordRequest {

	/**
	 * The active cryptographic security recovery token delivered out-of-band to the user.
	 */
	@NotBlank(message = "Token is required")
	private String token;

	/**
	 * The updated credential replacement string. Must comply with baseline length limits.
	 */
	@NotBlank(message = "New password is required")
	@Size(min = 6, message = "Password must be at least 6 characters")
	private String newPassword;

}