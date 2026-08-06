package com.ies.auth_service.controller;

import java.util.UUID;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ies.auth_service.dto.CitizenUserRequest;
import com.ies.auth_service.dto.ForgotPasswordRequest;
import com.ies.auth_service.dto.LoginRequest;
import com.ies.auth_service.dto.LoginResponse;
import com.ies.auth_service.dto.RegisterRequest;
import com.ies.auth_service.dto.ResetPasswordRequest;
import com.ies.auth_service.dto.StatusUpdateRequest;
import com.ies.auth_service.dto.UserResponse;
import com.ies.auth_service.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST controller that handles all authentication, registration, account
 * recovery, and user status management endpoints.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

	/**
	 * Service handling core authentication business logic.
	 */
	private final AuthService authService;

	/**
	 * Authenticates an existing user and returns a token payload.
	 *
	 * @param request the login credentials payload
	 * @return a {@link ResponseEntity} containing the generated
	 *         {@link LoginResponse}
	 */
	@PostMapping("/login")
	public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
		LoginResponse response = authService.login(request);
		return ResponseEntity.ok(response);
	}

	/**
	 * Provisions a new public citizen account.
	 *
	 * @param request the citizen user details payload
	 * @return a {@link ResponseEntity} with HTTP 201 Created and the generated UUID
	 */
	@PostMapping("/citizen")
	public ResponseEntity<UUID> createCitizenUser(@Valid @RequestBody CitizenUserRequest request) {
		UUID systemId = authService.createCitizenUser(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(systemId);
	}

	/**
	 * Registers a new administrative or staff member profile (Admin only).
	 *
	 * @param request the registration details payload
	 * @return a {@link ResponseEntity} wrapping the created profile's details
	 */
	@PostMapping("/register")
	public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
		UserResponse response = authService.register(request);
		return ResponseEntity.ok(response);
	}

	/**
	 * Initiates a password recovery sequence by sending a reset link via email.
	 *
	 * @param request the forgot password request payload containing the email
	 *                address
	 * @return a confirmation message string
	 */
	@PostMapping("/forgot-password")
	public ResponseEntity<String> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
		authService.forgotPassword(request);
		return ResponseEntity.ok("Password reset link has been generated and sent to your email.");
	}

	/**
	 * Resets a user password using a valid token.
	 *
	 * @param request the reset password request payload
	 * @return a confirmation message string
	 */
	@PostMapping("/reset-password")
	public ResponseEntity<String> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
		authService.resetPassword(request);
		return ResponseEntity.ok("Password has been reset successfully.");
	}

	/**
	 * Signals context logout, invalidating the active token.
	 *
	 * @param token the Authorization bearer token header string
	 * @return a confirmation message string
	 */
	@PostMapping("/logout")
	public ResponseEntity<String> logout(@RequestHeader("Authorization") String token) {
		authService.logout(token);
		return ResponseEntity.ok("Logged out successfully.");
	}

	/**
	 * Updates a specific worker's accessibility status (Admin only).
	 *
	 * @param id      the unique UUID identifier of the worker
	 * @param request the status update payload
	 * @return a confirmation message string
	 */
	@PatchMapping("/{id}/status")
	public ResponseEntity<String> updateWorkerStatus(@PathVariable UUID id,
			@Valid @RequestBody StatusUpdateRequest request) {
		authService.updateWorkerStatus(id, request);
		return ResponseEntity.ok("User status updated successfully to " + request.getStatus());
	}

	/**
	 * Looks up user information using their registered email address (Admin only).
	 *
	 * @param email the target email string
	 * @return a {@link ResponseEntity} detailing the fetched user metadata
	 */
	@GetMapping("/email/{email}")
	public ResponseEntity<UserResponse> getUserByEmail(@PathVariable String email) {
		UserResponse response = authService.findByEmail(email);
		return ResponseEntity.ok(response);
	}

	/**
	 * Retrieves the full list of registered case worker profiles (Admin only).
	 *
	 * @return a {@link ResponseEntity} containing the list of all case worker
	 *         {@link UserResponse} records
	 */
	@GetMapping("/case-workers")
	public ResponseEntity<List<UserResponse>> getAllCaseWorkers() {
		List<UserResponse> response = authService.getAllCaseWorkers();
		return ResponseEntity.ok(response);
	}

	/**
	 * Returns the currently authenticated principal's username.
	 *
	 * @param authentication the Spring Security authentication object
	 * @return the active identifier string
	 */
	@GetMapping("/me")
	public ResponseEntity<String> me(Authentication authentication) {
		return ResponseEntity.ok(authentication.getName());
	}

}