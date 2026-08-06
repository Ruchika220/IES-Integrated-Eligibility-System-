package com.ies.eligibility_service.service;

import com.ies.eligibility_service.dto.EligibilityRequest;
import com.ies.eligibility_service.dto.EligibilityResponse;

/**
 * Business service interface defining core operations for welfare benefit 
 * eligibility evaluations and result retrieval routines[cite: 31].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface EligibilityService {

    /**
     * Evaluates benefit eligibility for a given application request[cite: 31].
     *
     * @param request the {@link EligibilityRequest} payload containing the application number
     * @return the resulting {@link EligibilityResponse} determination
     */
    EligibilityResponse evaluate(EligibilityRequest request);

    /**
     * Retrieves an eligibility result record by its internal application database ID[cite: 31].
     *
     * @param applicationId the internal database ID of the application
     * @return the matching {@link EligibilityResponse} record
     */
    EligibilityResponse getResult(Long applicationId);

    /**
     * Retrieves an eligibility result record by its application tracking number string[cite: 31].
     *
     * @param applicationNumber the application tracking number
     * @return the matching {@link EligibilityResponse} record
     */
    EligibilityResponse getResult(String applicationNumber);
}