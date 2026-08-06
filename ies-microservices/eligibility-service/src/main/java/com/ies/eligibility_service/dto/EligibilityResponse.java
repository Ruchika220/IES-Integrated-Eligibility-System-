package com.ies.eligibility_service.dto;

import java.math.BigDecimal;

import com.ies.eligibility_service.enums.EligibilityStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object carrying comprehensive eligibility evaluation result details
 * for downstream presentation and API communication.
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
public class EligibilityResponse {

    /**
     * The unique database primary key ID of the eligibility record.
     */
    private Long id;

    /**
     * The internal database primary key ID of the linked application.
     */
    private Long applicationId;

    /**
     * The application tracking number string.
     */
    private String applicationNumber;

    /**
     * The internal ID of the citizen associated with the application.
     */
    private Long citizenId;

    /**
     * The internal ID of the welfare plan evaluated.
     */
    private Long planId;

    /**
     * The name of the evaluated welfare plan.
     */
    private String planName;

    /**
     * The final eligibility determination status (e.g., APPROVED, DENIED).
     */
    private EligibilityStatus status;

    /**
     * The financial benefit amount approved, if applicable.
     */
    private BigDecimal benefitAmount;

    /**
     * Detailed explanation outlining why the application was denied, if applicable.
     */
    private String denialReason;
}