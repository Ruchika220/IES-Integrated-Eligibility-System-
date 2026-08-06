package com.ies.benefit_service.mapper;

import org.springframework.stereotype.Component;

import com.ies.benefit_service.dto.BenefitResponse;
import com.ies.benefit_service.entity.BenefitTransaction;

/**
 * Mapper component responsible for converting benefit transaction entities into response DTOs[cite: 10].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Component
public class BenefitMapper {

    /**
     * Converts a {@link BenefitTransaction} entity into a {@link BenefitResponse} DTO[cite: 10].
     *
     * @param benefit the benefit transaction entity[cite: 10]
     * @return the mapped {@link BenefitResponse}[cite: 10]
     */
    public BenefitResponse toResponse(
            BenefitTransaction benefit) {

        return BenefitResponse.builder()
                .id(benefit.getId())
                .applicationId(benefit.getApplicationId())
                .citizenId(benefit.getCitizenId())
                .planId(benefit.getPlanId())
                .benefitAmount(benefit.getBenefitAmount())
                .transactionReference(
                        benefit.getTransactionReference())
                .benefitStatus(benefit.getBenefitStatus())
                .sentAt(benefit.getSentAt())
                .createdAt(benefit.getCreatedAt())
                .build();
    }

}