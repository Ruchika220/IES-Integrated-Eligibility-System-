package com.ies.application_service.dto.response;

import java.time.LocalDate;

import com.ies.application_service.enums.Gender;

import lombok.Builder;
import lombok.Data;

/**
 * Data Transfer Object representing kid details response[cite: 25].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Data
@Builder
public class KidDetailsResponse {

    /** The unique identifier of the kid record[cite: 25]. */
    private Long id;

    /** The identifier of the associated application[cite: 25]. */
    private Long applicationId;

    /** The name of the child[cite: 25]. */
    private String childName;

    /** The gender of the child[cite: 25]. */
    private Gender gender;

    /** The date of birth of the child[cite: 25]. */
    private LocalDate dateOfBirth;

    /** The age of the child[cite: 25]. */
    private Integer age;

    /** The Aadhaar number of the child[cite: 25]. */
    private String aadhaarNumber;

}