package com.ies.eligibility_service.dto.feign;

import com.ies.eligibility_service.enums.EducationQualification;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object carrying educational background particulars 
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
public class EducationDetailsResponse {

    /**
     * The unique database primary key ID of the education record.
     */
    private Long id;

    /**
     * The internal database ID of the linked application.
     */
    private Long applicationId;

    /**
     * The highest educational qualification level attained.
     */
    private EducationQualification highestQualification;

    /**
     * The calendar graduation year.
     */
    private Integer graduationYear;

    /**
     * The name of the university or educational institution attended.
     */
    private String universityName;

    /**
     * Flag indicating whether the applicant is currently enrolled in studies.
     */
    private Boolean currentlyStudying;
}