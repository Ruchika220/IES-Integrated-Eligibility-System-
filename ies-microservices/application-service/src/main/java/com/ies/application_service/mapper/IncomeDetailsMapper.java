package com.ies.application_service.mapper;

import org.springframework.stereotype.Component;

import com.ies.application_service.dto.response.IncomeDetailsResponse;
import com.ies.application_service.entity.IncomeDetails;

/**
 * Mapper component for converting IncomeDetails entities to IncomeDetails responses[cite: 47].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Component
public class IncomeDetailsMapper {

    /**
     * Converts an IncomeDetails entity into an IncomeDetailsResponse[cite: 47].
     *
     * @param income the income details entity[cite: 47]
     * @return the mapped IncomeDetailsResponse[cite: 47]
     */
    public IncomeDetailsResponse toResponse(IncomeDetails income) {

        return IncomeDetailsResponse.builder()
                .applicationId(income.getApplicationId())
                .employmentStatus(income.getEmploymentStatus())
                .monthlySalaryIncome(income.getMonthlySalaryIncome())
                .monthlyBusinessIncome(income.getMonthlyBusinessIncome())
                .monthlyPropertyIncome(income.getMonthlyPropertyIncome())
                .monthlyOtherIncome(income.getMonthlyOtherIncome())
                .totalMonthlyIncome(income.getTotalMonthlyIncome())
                .build();
    }
}