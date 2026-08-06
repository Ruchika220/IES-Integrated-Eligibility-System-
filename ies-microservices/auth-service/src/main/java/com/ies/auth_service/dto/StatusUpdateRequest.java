package com.ies.auth_service.dto;

import com.ies.auth_service.enums.AccountStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Data Transfer Object mapping state alterations targeting a profile lifecycle status tracking property.
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 11]
 */
@Data
public class StatusUpdateRequest {

	/**
	 * The explicit target account state assignment value (e.g., ACTIVE, LOCKED, DEACTIVATED).
	 */
	@NotNull(message = "Account status is required")
	private AccountStatus status;

}