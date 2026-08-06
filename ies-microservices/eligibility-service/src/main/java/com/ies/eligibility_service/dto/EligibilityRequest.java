package com.ies.eligibility_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object representing an eligibility evaluation request payload,
 * protected by validation constraints.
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
public class EligibilityRequest {

    /**
     * The unique application number to evaluate. Cannot be blank.
     */
    @NotBlank(message = "Application Number is required")
    private String applicationNumber;

    /**
     * The bearer authorization header forwarded for downstream service communication.
     */
    private String authorizationHeader;
}