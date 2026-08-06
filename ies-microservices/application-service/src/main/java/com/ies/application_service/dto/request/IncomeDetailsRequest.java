package com.ies.application_service.dto.request;

import java.math.BigDecimal;

import com.ies.application_service.enums.EmploymentStatus;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Data Transfer Object representing income details associated with an application[cite: 15].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Data
public class IncomeDetailsRequest {

	/** The current employment status[cite: 15]. */
	@NotNull
	private EmploymentStatus employmentStatus;
	
    /** The monthly salary income[cite: 15]. */
    @NotNull
    @DecimalMin("0.0")
    private BigDecimal monthlySalaryIncome;

    /** The monthly business income[cite: 15]. */
    @NotNull
    @DecimalMin("0.0")
    private BigDecimal monthlyBusinessIncome;

    /** The monthly property income[cite: 15]. */
    @NotNull
    @DecimalMin("0.0")
    private BigDecimal monthlyPropertyIncome;

    /** Any other monthly income[cite: 15]. */
    @NotNull
    @DecimalMin("0.0")
    private BigDecimal monthlyOtherIncome;

}