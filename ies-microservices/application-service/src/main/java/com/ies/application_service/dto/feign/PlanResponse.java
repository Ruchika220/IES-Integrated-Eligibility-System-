package com.ies.application_service.dto.feign;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.ies.application_service.enums.PlanFrequency;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object carrying comprehensive welfare plan response details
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
public class PlanResponse {

    /**
     * The unique database primary key ID.
     */
    private Long id;

    /**
     * The name of the welfare plan.
     */
    private String planName;

    /**
     * The category classification of the plan.
     */
    private String planCategory;

    /**
     * Descriptive text outlining plan rules and benefits.
     */
    private String description;

    /**
     * The financial benefit payout amount.
     */
    private BigDecimal benefitAmount;
    
    /**
     * The frequency of the plan (e.g., MONTHLY or ONCE).
     */
    private PlanFrequency frequency;

    /**
     * Minimum age qualification threshold.
     */
    private Integer minAge;

    /**
     * Maximum age qualification threshold.
     */
    private Integer maxAge;

    /**
     * Maximum annual income limit threshold.
     */
    private BigDecimal incomeLimit;

    /**
     * Indicates whether employment is required for eligibility.
     */
    private Boolean employmentRequired;

    /**
     * Maximum number of dependent children allowed.
     */
    private Integer maxChildren;

    /**
     * Operational active status flag.
     */
    private Boolean active;

    /**
     * Timestamp recording when the plan record was created.
     */
    private LocalDateTime createdAt;
}