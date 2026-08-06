package com.ies.benefit_service.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * Data Transfer Object representing a request to disburse a benefit.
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
public class DisburseBenefitRequest {

	/**
	 * The application number for which the benefit is to be disbursed. Cannot be
	 * null.
	 */
	@NotNull(message = "Application Id is required")
	private String applicationNumber;

}