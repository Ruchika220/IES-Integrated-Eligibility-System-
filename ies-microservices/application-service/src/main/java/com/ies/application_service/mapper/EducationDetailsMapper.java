package com.ies.application_service.mapper;

import org.springframework.stereotype.Component;

import com.ies.application_service.dto.response.EducationDetailsResponse;
import com.ies.application_service.entity.EducationDetails;

/**
 * Mapper component for converting EducationDetails entities to EducationDetails responses[cite: 45].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Component
public class EducationDetailsMapper {

    /**
     * Converts an EducationDetails entity into an EducationDetailsResponse[cite: 45].
     *
     * @param education the education details entity[cite: 45]
     * @return the mapped EducationDetailsResponse[cite: 45]
     */
    public EducationDetailsResponse toResponse(EducationDetails education) {

        return EducationDetailsResponse.builder()
                .applicationId(education.getApplicationId())
                .highestQualification(education.getHighestQualification())
                .universityName(education.getUniversityName())
                .passingYear(education.getPassingYear())
                .percentage(education.getPercentage())
                .build();

    }

}