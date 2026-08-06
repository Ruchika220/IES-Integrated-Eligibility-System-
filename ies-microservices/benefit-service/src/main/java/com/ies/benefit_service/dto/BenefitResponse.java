package com.ies.benefit_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.ies.benefit_service.enums.BenefitStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object representing a benefit disbursement response.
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
public class BenefitResponse {

	/** The internal primary key identifier. */
	private Long id;

	/** The internal application ID. */
	private Long applicationId;

	/** The citizen ID associated with the benefit. */
	private Long citizenId;

	/** The benefit plan ID. */
	private Long planId;

	/** The disbursed monetary benefit amount. */
	private BigDecimal benefitAmount;

	/** The transaction reference code for the disbursement. */
	private String transactionReference;

	/** The current status of the benefit disbursement. */
	private BenefitStatus benefitStatus;

	/** The timestamp when the benefit was sent. */
	private LocalDateTime sentAt;

	/** The timestamp when the record was created. */
	private LocalDateTime createdAt;

}