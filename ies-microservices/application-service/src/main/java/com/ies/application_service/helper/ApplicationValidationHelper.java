package com.ies.application_service.helper;

import org.springframework.stereotype.Component;

import com.ies.application_service.dto.feign.PlanResponse;
import com.ies.application_service.entity.Application;
import com.ies.application_service.enums.ApplicationStatus;
import com.ies.application_service.exceptions.BadRequestException;

/**
 * Helper component for validating plans and application draft states[cite: 42].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Component
public class ApplicationValidationHelper {

    /**
     * Validates that a plan exists and is active[cite: 42].
     *
     * @param plan the plan response to validate[cite: 42]
     */
    public void validatePlan(PlanResponse plan) {

        if (plan == null) {
            throw new BadRequestException("Plan not found.");
        }

        if (!Boolean.TRUE.equals(plan.getActive())) {
            throw new BadRequestException("Selected plan is inactive.");
        }

    }

    /**
     * Validates that an application is currently in a draft state[cite: 42].
     *
     * @param application the application to validate[cite: 42]
     */
    public void validateDraft(Application application) {

        if (application.getStatus() != ApplicationStatus.DRAFT) {
            throw new BadRequestException(
                    "Only draft applications can be modified.");
        }

    }

}