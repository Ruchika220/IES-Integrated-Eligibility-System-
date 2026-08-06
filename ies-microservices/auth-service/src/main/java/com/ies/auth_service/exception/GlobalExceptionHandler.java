package com.ies.auth_service.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ies.auth_service.dto.ErrorResponse;

/**
 * Centralized exception handling interceptor that catches application errors thrown by 
 * controller endpoints and normalizes them into standard, structured {@link ErrorResponse} responses.
 * <p>
 * Isolates error generation logic from business paths and ensures unified client-side tracking codes.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 22]
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	/**
	 * Captures and handles structural validation exceptions triggered by input constraints 
	 * defined on incoming controller DTO parameters marked with {@code @Valid}.
	 *
	 * @param ex the intercepted validation exception containing granular property violations
	 * @return a {@link ResponseEntity} wrapping the mapped error dictionary with an HTTP 400 code[cite: 22]
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {
		Map<String, String> errors = new HashMap<>();

		ex.getBindingResult().getFieldErrors().forEach(error ->
				errors.put(error.getField(), error.getDefaultMessage()));

		ErrorResponse errorResponse = ErrorResponse.builder()
				.timestamp(LocalDateTime.now())
				.status(HttpStatus.BAD_REQUEST.value())
				.message("Validation Failed")
				.errors(errors)
				.build();

		return ResponseEntity.badRequest().body(errorResponse);
	}

	/**
	 * Captures generic request validation and client runtime rule discrepancies.
	 *
	 * @param ex the thrown operational exception context data
	 * @return a {@link ResponseEntity} structure capturing the issue with an HTTP 400 tracking state[cite: 22]
	 */
	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<ErrorResponse> handleBadRequest(BadRequestException ex) {
		ErrorResponse response = ErrorResponse.builder()
				.timestamp(LocalDateTime.now())
				.status(HttpStatus.BAD_REQUEST.value())
				.message(ex.getMessage())
				.errors(null)
				.build();

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	}

	/**
	 * Intercepts indexing misses where internal records are missing or query filters fail to match database tracks.
	 *
	 * @param ex the missing record exception details
	 * @return a {@link ResponseEntity} structure capturing the issue with an HTTP 404 tracking state[cite: 22]
	 */
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex) {
		ErrorResponse response = ErrorResponse.builder()
				.timestamp(LocalDateTime.now())
				.status(HttpStatus.NOT_FOUND.value())
				.message(ex.getMessage())
				.errors(null)
				.build();

		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
	}

	/**
	 * Captures unique index constraint collisions before they crash the lower persistence engine context.
	 *
	 * @param ex the database duplication trace warning details
	 * @return a {@link ResponseEntity} structure capturing the issue with an HTTP 409 tracking state[cite: 22]
	 */
	@ExceptionHandler(DuplicateResourceException.class)
	public ResponseEntity<ErrorResponse> handleDuplicateResource(DuplicateResourceException ex) {
		ErrorResponse response = ErrorResponse.builder()
				.timestamp(LocalDateTime.now())
				.status(HttpStatus.CONFLICT.value())
				.message(ex.getMessage())
				.errors(null)
				.build();

		return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
	}

	/**
	 * Intercepts identity calls crossing authorization zones to block workflow execution.
	 *
	 * @param ex the context violation metrics details
	 * @return a {@link ResponseEntity} structure capturing the issue with an HTTP 403 tracking state[cite: 22]
	 */
	@ExceptionHandler(ForbiddenException.class)
	public ResponseEntity<ErrorResponse> handleForbidden(ForbiddenException ex) {
		ErrorResponse response = ErrorResponse.builder()
				.timestamp(LocalDateTime.now())
				.status(HttpStatus.FORBIDDEN.value())
				.message(ex.getMessage())
				.errors(null)
				.build();

		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
	}

}