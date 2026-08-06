package com.ies.auth_service.dto;

import java.time.LocalDateTime;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Standard data structure used to return consistent error details across API endpoints.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponse {

	/**
	 * The exact date and time when the error occurred.
	 */
	private LocalDateTime timestamp;

	/**
	 * The numerical HTTP status code.
	 */
	private int status;

	/**
	 * A summary message describing the error.
	 */
	private String message;

	/**
	 * A map capturing granular field-level validation failures.
	 */
	private Map<String, String> errors;

}