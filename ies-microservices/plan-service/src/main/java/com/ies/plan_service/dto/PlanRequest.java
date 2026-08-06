package com.ies.plan_service.dto;

import java.math.BigDecimal;

import com.ies.plan_service.enums.PlanFrequency;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object representing a welfare plan creation or update request payload,
 * protected by validation constraints.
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
public class PlanRequest {

    /**
     * The unique name of the welfare plan. Cannot be blank.
     */
    @NotBlank(message = "Plan name is required")
    private String planName;

    /**
     * The category classification of the welfare plan. Cannot be blank.
     */
    @NotBlank(message = "Plan category is required")
    private String planCategory;

    /**
     * A detailed description outlining plan rules, objectives, and scope.
     */
    private String description;

    /**
     * The standard financial benefit payout amount. Must be greater than zero.
     */
    @NotNull(message = "Benefit amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Benefit amount must be greater than zero")
    private BigDecimal benefitAmount;
    
    /**
     * The frequency of the plan (e.g., MONTHLY or ONCE).
     */
    @NotNull(message = "Plan frequency is required")
    private PlanFrequency frequency;

    /**
     * The minimum age eligibility threshold for applicants.
     */
    private Integer minAge;

    /**
     * The maximum age eligibility threshold for applicants.
     */
    private Integer maxAge;

    /**
     * The maximum annual income limit threshold required to qualify for the plan.
     */
    private BigDecimal incomeLimit;

    /**
     * Flag indicating whether employment status is mandatory for eligibility.
     */
    private Boolean employmentRequired;

    /**
     * The maximum number of dependent children permitted under plan rules.
     */
    private Integer maxChildren;

    /**
     * Initial activation status flag for the plan.
     */
    private Boolean active;
}