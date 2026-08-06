package com.ies.application_service.mapper;

import org.springframework.stereotype.Component;

import com.ies.application_service.dto.response.KidDetailsResponse;
import com.ies.application_service.entity.KidDetails;

/**
 * Mapper component for converting KidDetails entities to KidDetails responses[cite: 48].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Component
public class KidDetailsMapper {

    /**
     * Converts a KidDetails entity into a KidDetailsResponse[cite: 48].
     *
     * @param kid the kid details entity[cite: 48]
     * @return the mapped KidDetailsResponse[cite: 48]
     */
    public KidDetailsResponse toResponse(KidDetails kid){

        return KidDetailsResponse.builder()
                .id(kid.getId())
                .applicationId(kid.getApplicationId())
                .childName(kid.getChildName())
                .gender(kid.getGender())
                .dateOfBirth(kid.getDateOfBirth())
                .age(kid.getAge())
                .aadhaarNumber(kid.getAadhaarNumber())
                .build();

    }

}