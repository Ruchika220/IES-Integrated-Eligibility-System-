package com.ies.eligibility_service.dto.feign;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ies.eligibility_service.enums.Gender;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object carrying citizen profile details fetched from the citizen microservice.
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
public class CitizenResponse {

    /**
     * The unique database primary key ID of the citizen.
     */
    private Long id;

    /**
     * The unique user account UUID linked to the citizen profile.
     */
    private UUID userId;

    /**
     * The first name of the citizen.
     */
    private String firstName;

    /**
     * The last name of the citizen.
     */
    private String lastName;

    /**
     * The full name of the citizen.
     */
    private String fullName;

    /**
     * The electronic mail address of the citizen.
     */
    private String email;

    /**
     * The mobile phone contact number of the citizen.
     */
    private String mobileNumber;

    /**
     * The date of birth of the citizen.
     */
    @JsonProperty("dob")
    private LocalDate dateOfBirth;

    /**
     * The gender classification of the citizen.
     */
    private Gender gender;

    /**
     * The government identification number of the citizen.
     */
    private String aadhaarNumber;

    /**
     * The social security or alternative identification number.
     */
    private String ssn;

    /**
     * Flag indicating whether the citizen identity has been verified.
     */
    private Boolean verified;

    /**
     * Timestamp recording when the citizen record was created.
     */
    private LocalDateTime createdAt;

    /**
     * Timestamp recording when the citizen record was last updated.
     */
    private LocalDateTime updatedAt;
}