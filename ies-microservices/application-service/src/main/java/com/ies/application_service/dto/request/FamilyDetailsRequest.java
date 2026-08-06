package com.ies.application_service.dto.request;

import com.ies.application_service.enums.MaritalStatus;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Data Transfer Object representing family details associated with an application[cite: 14].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Data
public class FamilyDetailsRequest {

    /** The marital status of the applicant[cite: 14]. */
    @NotNull
    private MaritalStatus maritalStatus;

    /** The name of the spouse, if applicable[cite: 14]. */
    private String spouseName;

    /** The number of children[cite: 14]. */
    @NotNull
    @Min(0)
    private Integer numberOfChildren;

    /** The total number of family members[cite: 14]. */
    @NotNull
    @Min(1)
    private Integer familyMembers;

}