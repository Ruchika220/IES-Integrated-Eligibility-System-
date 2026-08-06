package com.ies.application_service.dto.response;

import com.ies.application_service.enums.MaritalStatus;

import lombok.Builder;
import lombok.Data;

/**
 * Data Transfer Object representing family details response[cite: 23].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Data
@Builder
public class FamilyDetailsResponse {

    /** The identifier of the associated application[cite: 23]. */
    private Long applicationId;

    /** The marital status of the applicant[cite: 23]. */
    private MaritalStatus maritalStatus;

    /** The name of the spouse[cite: 23]. */
    private String spouseName;

    /** The number of children[cite: 23]. */
    private Integer numberOfChildren;

    /** The total number of family members[cite: 23]. */
    private Integer familyMembers;

}