package com.ies.application_service.dto.response;

import com.ies.application_service.enums.EducationQualification;

import lombok.Builder;
import lombok.Data;

/**
 * Data Transfer Object representing education details response[cite: 22].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Data
@Builder
public class EducationDetailsResponse {

    /** The identifier of the associated application[cite: 22]. */
    private Long applicationId;

    /** The highest educational qualification[cite: 22]. */
    private EducationQualification highestQualification;

    /** The name of the university or institution[cite: 22]. */
    private String universityName;

    /** The year of passing[cite: 22]. */
    private Integer passingYear;

    /** The percentage secured[cite: 22]. */
    private Double percentage;

}