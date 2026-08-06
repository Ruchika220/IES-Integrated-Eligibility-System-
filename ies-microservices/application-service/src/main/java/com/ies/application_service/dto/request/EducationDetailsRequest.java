package com.ies.application_service.dto.request;

import com.ies.application_service.enums.EducationQualification;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Data Transfer Object representing education details for an application[cite: 13].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Data
public class EducationDetailsRequest {

    /** The highest education qualification achieved[cite: 13]. */
    @NotNull
    private EducationQualification highestQualification;

    /** The name of the university or institution[cite: 13]. */
    @NotBlank
    private String universityName;

    /** The year of passing[cite: 13]. */
    @NotNull
    private Integer passingYear;

    /** The percentage secured, ranging from 0.0 to 100.0[cite: 13]. */
    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("100.0")
    private Double percentage;

}