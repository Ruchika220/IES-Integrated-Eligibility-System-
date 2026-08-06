package com.ies.auth_service.service;

import java.util.UUID;
import java.util.List;

import com.ies.auth_service.dto.CitizenUserRequest;
import com.ies.auth_service.dto.ForgotPasswordRequest;
import com.ies.auth_service.dto.LoginRequest;
import com.ies.auth_service.dto.LoginResponse;
import com.ies.auth_service.dto.RegisterRequest;
import com.ies.auth_service.dto.ResetPasswordRequest;
import com.ies.auth_service.dto.StatusUpdateRequest;
import com.ies.auth_service.dto.UserResponse;

/**
 * Core business service interface orchestrating authentication, identity lifecycle registration,
 * credential recovery pathways, and programmatic session revocations.
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 31]
 */
public interface AuthService {
	/**
	 * Retrieves all registered case worker profiles for administrative management views.
	 *
	 * @return a list of {@link UserResponse} view models representing all case workers
	 */
	List<UserResponse> getAllCaseWorkers();
	/**
	 * Locates a user account record matching the explicit target lookup email string.
	 *
	 * @param email the unique electronic mail address to query against the persistent registry
	 * @return a data transfer view model containing target user metadata profiles[cite: 31]
	 */
	UserResponse findByEmail(String email);

	/**
	 * Onboards an internal enterprise system employee or case worker instance.
	 * Generates a temporary access key credential and dispatches setup details out-of-band.
	 *
	 * @param request the registration details container capturing worker information
	 * @return the saved user metadata representation mapping the new account entry[cite: 31]
	 */
	UserResponse register(RegisterRequest request);

	/**
	 * Authenticates credentials submitted during security challenges.
	 * Evaluates security locking matrix constraints and tracking rules before issuing active sessions.
	 *
	 * @param request the challenge credentials containing email and password attributes
	 * @return a token payload wrapper granting platform system access context[cite: 31]
	 */
	LoginResponse login(LoginRequest request);

	/**
	 * Provisions a self-service public consumer citizen registration account instantly.
	 *
	 * @param request the details container capturing citizen contact metrics
	 * @return the auto-assigned unique database primary tracking key identifier[cite: 31]
	 */
	UUID createCitizenUser(CitizenUserRequest request);

	/**
	 * Initiates out-of-band communication containing single-use password recovery paths.
	 *
	 * @param request the container mapping the target identity email requested for recovery[cite: 31]
	 */
	void forgotPassword(ForgotPasswordRequest request);

	/**
	 * Consumes verification signature traces to re-sync security credential mapping records.
	 *
	 * @param request the container combining valid single-use tokens and updated credential maps[cite: 31]
	 */
	void resetPassword(ResetPasswordRequest request);

	/**
	 * Executes administrative overrides altering account capability states targeting internal workers.
	 *
	 * @param userId the system primary key tracking the target account entity
	 * @param request the structural status configuration changes being applied[cite: 31]
	 */
	void updateWorkerStatus(UUID userId, StatusUpdateRequest request);

	/**
	 * Explicitly destroys session validity records by intercepting and blacklisting the provided token.
	 *
	 * @param authorizationHeader the raw Bearer string block passed inside incoming HTTP request context[cite: 31]
	 */
	void logout(String authorizationHeader);

}