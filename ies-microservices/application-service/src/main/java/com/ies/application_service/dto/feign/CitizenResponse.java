package com.ies.application_service.dto.feign;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.ies.application_service.enums.Gender;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object carrying comprehensive citizen profile response details 
 * for downstream presentation and API communication.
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
     * The unique database primary key ID.
     */
    private Long id;

    /**
     * The system-generated unique tracking number assigned to the citizen profile.
     */
    private String citizenNumber;

    /**
     * The full legal name of the citizen.
     */
    private String fullName;

    /**
     * The email address of the citizen.
     */
    private String email;

    /**
     * The 10-digit phone number of the citizen.
     */
    private String phoneNumber;

    /**
     * Flag indicating portal access privileges.
     */
    private Boolean portalAccess;

    /**
     * Date of birth.
     */
    private LocalDate dob;

    /**
     * Gender classification.
     */
    private Gender gender;

    /**
     * The government identification number associated with the citizen profile.
     */
    private String aadhaarNumber;

    /**
     * Residential address details.
     */
    private String address;

    /**
     * City location.
     */
    private String city;

    /**
     * State location.
     */
    private String state;

    /**
     * Postal pin code.
     */
    private String pincode;

    /**
     * Timestamp recording when the citizen profile record was created.
     */
    private LocalDateTime createdAt;

    /**
     * The unique account UUID linked to this citizen profile.
     */
    private UUID userId;
}