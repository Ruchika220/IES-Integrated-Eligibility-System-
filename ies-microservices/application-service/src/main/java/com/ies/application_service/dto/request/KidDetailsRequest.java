package com.ies.application_service.dto.request;

import java.time.LocalDate;

import com.ies.application_service.enums.Gender;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * Data Transfer Object representing child details associated with an application[cite: 16].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Data
public class KidDetailsRequest {

    /** The name of the child[cite: 16]. */
    @NotBlank
    private String childName;

    /** The gender of the child[cite: 16]. */
    @NotNull
    private Gender gender;

    /** The date of birth of the child[cite: 16]. */
    @NotNull
    private LocalDate dateOfBirth;

    /** The Aadhaar identification number of the child[cite: 16]. */
    @NotBlank
    private String aadhaarNumber;

}