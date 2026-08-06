package com.ies.eligibility_service.dto.feign;

import java.time.LocalDate;

import com.ies.eligibility_service.enums.Gender;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object carrying dependent child details 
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
public class KidDetailsResponse {

    /**
     * The unique database primary key ID of the child record.
     */
    private Long id;

    /**
     * The internal database ID of the linked application.
     */
    private Long applicationId;

    /**
     * The full name of the child.
     */
    private String childName;

    /**
     * The gender classification of the child.
     */
    private Gender gender;

    /**
     * The date of birth of the child.
     */
    private LocalDate dateOfBirth;

    /**
     * The calculated age of the child.
     */
    private Integer age;

    /**
     * The government identification number of the child.
     */
    private String aadhaarNumber;
}