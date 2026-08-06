package com.ies.plan_service.mapper;

import org.springframework.stereotype.Component;

import com.ies.plan_service.dto.PlanRequest;
import com.ies.plan_service.dto.PlanResponse;
import com.ies.plan_service.entity.Plan;

/**
 * Component responsible for mapping data between {@link PlanRequest}, 
 * {@link Plan} entities, and {@link PlanResponse} objects.
 *
 * @author IES
 * @version 1.1
 * @since 2026
 */
@Component
public class PlanMapper {

    /**
     * Converts a {@link PlanRequest} payload into a persistent {@link Plan} entity.
     *
     * @param request the incoming plan request DTO
     * @return the populated {@link Plan} entity instance
     */
    public Plan toEntity(PlanRequest request) {
        return Plan.builder()
                .planName(request.getPlanName())
                .planCategory(request.getPlanCategory())
                .description(request.getDescription())
                .benefitAmount(request.getBenefitAmount())
                .frequency(request.getFrequency())
                .minAge(request.getMinAge())
                .maxAge(request.getMaxAge())
                .incomeLimit(request.getIncomeLimit())
                .employmentRequired(request.getEmploymentRequired())
                .maxChildren(request.getMaxChildren())
                .active(request.getActive())
                .build();
    }

    /**
     * Converts a persistent {@link Plan} entity into a {@link PlanResponse} presentation DTO.
     *
     * @param plan the database plan entity
     * @return the populated {@link PlanResponse} instance
     */
    public PlanResponse toResponse(Plan plan) {
        return PlanResponse.builder()
                .id(plan.getId())
                .planName(plan.getPlanName())
                .planCategory(plan.getPlanCategory())
                .description(plan.getDescription())
                .benefitAmount(plan.getBenefitAmount())
                .frequency(plan.getFrequency())
                .minAge(plan.getMinAge())
                .maxAge(plan.getMaxAge())
                .incomeLimit(plan.getIncomeLimit())
                .employmentRequired(plan.getEmploymentRequired())
                .maxChildren(plan.getMaxChildren())
                .active(plan.getActive())
                .createdAt(plan.getCreatedAt())
                .build();
    }
}