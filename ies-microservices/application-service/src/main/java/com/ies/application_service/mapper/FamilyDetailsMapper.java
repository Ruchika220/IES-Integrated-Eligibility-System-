package com.ies.application_service.mapper;

import org.springframework.stereotype.Component;

import com.ies.application_service.dto.response.FamilyDetailsResponse;
import com.ies.application_service.entity.FamilyDetails;

/**
 * Mapper component for converting FamilyDetails entities to FamilyDetails responses[cite: 46].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Component
public class FamilyDetailsMapper {

    /**
     * Converts a FamilyDetails entity into a FamilyDetailsResponse[cite: 46].
     *
     * @param family the family details entity[cite: 46]
     * @return the mapped FamilyDetailsResponse[cite: 46]
     */
    public FamilyDetailsResponse toResponse(FamilyDetails family) {

        return FamilyDetailsResponse.builder()
                .applicationId(family.getApplicationId())
                .maritalStatus(family.getMaritalStatus())
                .spouseName(family.getSpouseName())
                .numberOfChildren(family.getNumberOfChildren())
                .familyMembers(family.getFamilyMembers())
                .build();

    }

}