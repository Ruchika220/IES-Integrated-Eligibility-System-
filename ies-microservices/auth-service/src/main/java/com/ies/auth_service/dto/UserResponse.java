package com.ies.auth_service.dto;

import java.util.UUID;

import com.ies.auth_service.enums.AccountStatus;
import com.ies.auth_service.enums.Role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * General comprehensive profile view model returned across safe querying APIs.
 * <p>
 * Aggregates public and system metadata related to a specific identity target, omitting credentials.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 12]
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

	/**
	 * The primary unique lookup system key identifying this entity.
	 */
	private UUID id;

	/**
	 * The registered name attribute representing the user entity.
	 */
	private String name;

	/**
	 * The corresponding verified primary electronic email identification string.
	 */
	private String email;

	/**
	 * The contact cell number mapped to this specific user profile record.
	 */
	private String phoneNumber;

	/**
	 * The current Authorization role controlling contextual platform functionality access.
	 */
	private Role role;

	/**
	 * The specific runtime access status tracking variable applied to this profile context.
	 */
	private AccountStatus status;

}