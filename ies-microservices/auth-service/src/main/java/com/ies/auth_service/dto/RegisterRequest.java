package com.ies.auth_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object tracking internal administrative/worker profile registration requests.
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 9]
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

	/**
	 * The full name of the incoming worker or manager instance.
	 */
	@NotBlank(message = "Name is required")
	private String name;

	/**
	 * The primary business email address assigned to this user entity.
	 */
	@NotBlank(message = "Email is required")
	@Email(message = "Invalid email format")
	private String email;

	/**
	 * The contact mobile number. Must contain exactly 10 digits without spaces or special symbols.
	 */
	@NotBlank(message = "Phone number is required")
	@Pattern(
		regexp = "^[0-9]{10}$",
		message = "Phone number must contain exactly 10 digits"
	)
	private String phoneNumber;

}