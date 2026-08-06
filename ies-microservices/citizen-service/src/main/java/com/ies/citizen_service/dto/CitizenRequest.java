package com.ies.citizen_service.dto;

import java.time.LocalDate;

import com.ies.citizen_service.enums.Gender;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object representing a citizen registration or profile update request payload, 
 * protected by validation annotations.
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
public class CitizenRequest {

    /**
     * The full legal name of the citizen. Cannot be blank.
     */
    @NotBlank(message = "Full name is required")
    private String fullName;

    /**
     * The electronic mail address of the citizen. Must follow a valid format if provided.
     */
    @Email(message = "Invalid email")
    private String email;

    /**
     * The mobile phone number of the citizen. Must contain exactly 10 digits.
     */
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "\\d{10}", message = "Phone number must contain exactly 10 digits")
    private String phoneNumber;

    /**
     * The user account password for self-registration access.
     */
    private String password;

    /**
     * Indicates whether portal access is enabled for the citizen user.
     */
    @NotNull(message = "Portal access is required")
    private Boolean portalAccess;

    /**
     * The date of birth of the citizen. Cannot be null.
     */
    @NotNull(message = "Date of birth is required")
    private LocalDate dob;

    /**
     * The gender classification of the citizen. Cannot be null.
     */
    @NotNull(message = "Gender is required")
    private Gender gender;

    /**
     * The unique government identification number associated with the citizen.
     */
    @NotBlank(message = "Aadhaar number is required")
    private String aadhaarNumber;

    /**
     * Residential street address line.
     */
    private String address;

    /**
     * City of residence.
     */
    private String city;

    /**
     * State or province of residence.
     */
    private String state;

    /**
     * Postal pin code.
     */
    private String pincode;
}