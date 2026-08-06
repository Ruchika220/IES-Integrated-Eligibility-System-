package com.ies.eligibility_service.dto.feign;

import com.ies.eligibility_service.enums.MaritalStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object carrying family composition and marital status details 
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
public class FamilyDetailsResponse {

    /**
     * The unique database primary key ID of the family record.
     */
    private Long id;

    /**
     * The internal database ID of the linked application.
     */
    private Long applicationId;

    /**
     * The marital status classification of the applicant.
     */
    private MaritalStatus maritalStatus;

    /**
     * The total number of children in the family.
     */
    private Integer numberOfChildren;

    /**
     * The total number of financial dependents.
     */
    private Integer numberOfDependents;
}