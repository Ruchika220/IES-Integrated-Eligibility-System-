package com.ies.eligibility_service.mapper;

import org.springframework.stereotype.Component;

import com.ies.eligibility_service.dto.EligibilityResponse;
import com.ies.eligibility_service.entity.EligibilityResult;

/**
 * Component responsible for mapping persistent {@link EligibilityResult} entities 
 * into {@link EligibilityResponse} presentation DTOs[cite: 28].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Component
public class EligibilityMapper {

    /**
     * Converts an {@link EligibilityResult} entity into an {@link EligibilityResponse} DTO[cite: 28].
     *
     * @param result the database eligibility result entity
     * @return the populated {@link EligibilityResponse} instance
     */
    public EligibilityResponse toResponse(EligibilityResult result) {
        return EligibilityResponse.builder()
                .id(result.getId())
                .applicationId(result.getApplicationId())
                .applicationNumber(result.getApplicationNumber())
                .citizenId(result.getCitizenId())
                .planId(result.getPlanId())
                .planName(result.getPlanName())
                .status(result.getStatus())
                .benefitAmount(result.getBenefitAmount())
                .denialReason(result.getDenialReason())
                .build();
    }
}