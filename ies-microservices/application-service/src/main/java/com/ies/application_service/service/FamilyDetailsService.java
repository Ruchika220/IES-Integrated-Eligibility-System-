package com.ies.application_service.service;

import com.ies.application_service.dto.request.FamilyDetailsRequest;
import com.ies.application_service.dto.response.FamilyDetailsResponse;

/**
 * Service interface for managing family details associated with applications[cite: 59].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface FamilyDetailsService {

    /**
     * Adds family details to an application[cite: 59].
     *
     * @param applicationNumber the application reference number[cite: 59]
     * @param request the family details request payload[cite: 59]
     * @param token the security token[cite: 59]
     * @return the family details response[cite: 59]
     */
    FamilyDetailsResponse addFamilyDetails(
            String applicationNumber,
            FamilyDetailsRequest request,
            String token);

    /**
     * Retrieves family details for an application[cite: 59].
     *
     * @param applicationNumber the application reference number[cite: 59]
     * @param token the security token[cite: 59]
     * @return the family details response[cite: 59]
     */
    FamilyDetailsResponse getFamilyDetails(
            String applicationNumber,
            String token);

    /**
     * Updates existing family details for an application[cite: 59].
     *
     * @param applicationNumber the application reference number[cite: 59]
     * @param request the family details request payload[cite: 59]
     * @param token the security token[cite: 59]
     * @return the updated family details response[cite: 59]
     */
    FamilyDetailsResponse updateFamilyDetails(
            String applicationNumber,
            FamilyDetailsRequest request,
            String token);

}