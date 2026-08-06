package com.ies.eligibility_service.dto.feign;

import java.math.BigDecimal;

import com.ies.eligibility_service.enums.EmploymentStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object carrying income and employment earnings details 
 * fetched via OpenFeign.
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
public class IncomeDetailsResponse {

    /**
     * The unique database primary key ID of the income record.
     */
    private Long id;

    /**
     * The internal database ID of the linked application.
     */
    private Long applicationId;

    /**
     * The employment status classification of the applicant.
     */
    private EmploymentStatus employmentStatus;

    /**
     * The monthly salary earnings income amount.
     */
    private BigDecimal monthlySalaryIncome;

    /**
     * The monthly business revenue earnings income amount.
     */
    private BigDecimal monthlyBusinessIncome;

    /**
     * The monthly property rental or investment income amount.
     */
    private BigDecimal monthlyPropertyIncome;

    /**
     * Any other miscellaneous monthly income amount.
     */
    private BigDecimal monthlyOtherIncome;

    /**
     * The calculated total aggregate monthly income.
     */
    private BigDecimal totalMonthlyIncome;
}