package com.ies.application_service.dto.response;

import java.math.BigDecimal;

import com.ies.application_service.enums.EmploymentStatus;

import lombok.Builder;
import lombok.Data;

/**
 * Data Transfer Object representing income details response[cite: 24].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Data
@Builder
public class IncomeDetailsResponse {

    /** The identifier of the associated application[cite: 24]. */
    private Long applicationId;

    /** The employment status of the applicant[cite: 24]. */
    private EmploymentStatus employmentStatus;
    
    /** The monthly salary income[cite: 24]. */
    private BigDecimal monthlySalaryIncome;

    /** The monthly business income[cite: 24]. */
    private BigDecimal monthlyBusinessIncome;

    /** The monthly property income[cite: 24]. */
    private BigDecimal monthlyPropertyIncome;

    /** Any other monthly income[cite: 24]. */
    private BigDecimal monthlyOtherIncome;

    /** The total monthly income[cite: 24]. */
    private BigDecimal totalMonthlyIncome;

}