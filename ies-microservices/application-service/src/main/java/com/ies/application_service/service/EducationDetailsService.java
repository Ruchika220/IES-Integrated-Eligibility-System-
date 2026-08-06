package com.ies.application_service.service;

import com.ies.application_service.dto.request.EducationDetailsRequest;
import com.ies.application_service.dto.response.EducationDetailsResponse;

/**
 * Service interface for managing education details associated with applications[cite: 58].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface EducationDetailsService {

    /**
     * Adds education details to an application[cite: 58].
     *
     * @param applicationNumber the application reference number[cite: 58]
     * @param request the education details request payload[cite: 58]
     * @param token the security token[cite: 58]
     * @return the education details response[cite: 58]
     */
    EducationDetailsResponse addEducationDetails(
            String applicationNumber,
            EducationDetailsRequest request,
            String token);

    /**
     * Retrieves education details for an application[cite: 58].
     *
     * @param applicationNumber the application reference number[cite: 58]
     * @param token the security token[cite: 58]
     * @return the education details response[cite: 58]
     */
    EducationDetailsResponse getEducationDetails(
            String applicationNumber,
            String token);

    /**
     * Updates existing education details for an application[cite: 58].
     *
     * @param applicationNumber the application reference number[cite: 58]
     * @param request the education details request payload[cite: 58]
     * @param token the security token[cite: 58]
     * @return the updated education details response[cite: 58]
     */
    EducationDetailsResponse updateEducationDetails(
            String applicationNumber,
            EducationDetailsRequest request,
            String token);

}