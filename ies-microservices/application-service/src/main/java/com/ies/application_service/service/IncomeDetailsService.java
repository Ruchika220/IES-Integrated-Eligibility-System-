package com.ies.application_service.service;

import com.ies.application_service.dto.request.IncomeDetailsRequest;
import com.ies.application_service.dto.response.IncomeDetailsResponse;

/**
 * Service interface for managing income details associated with applications[cite: 60].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface IncomeDetailsService {

    /**
     * Adds income details to an application[cite: 60].
     *
     * @param applicationNumber the application reference number[cite: 60]
     * @param request the income details request payload[cite: 60]
     * @param token the security token[cite: 60]
     * @return the income details response[cite: 60]
     */
    IncomeDetailsResponse addIncomeDetails(
            String applicationNumber,
            IncomeDetailsRequest request,
            String token);

    /**
     * Retrieves income details for an application[cite: 60].
     *
     * @param applicationNumber the application reference number[cite: 60]
     * @param token the security token[cite: 60]
     * @return the income details response[cite: 60]
     */
    IncomeDetailsResponse getIncomeDetails(
            String applicationNumber,
            String token);

    /**
     * Updates existing income details for an application[cite: 60].
     *
     * @param applicationNumber the application reference number[cite: 60]
     * @param request the income details request payload[cite: 60]
     * @param token the security token[cite: 60]
     * @return the updated income details response[cite: 60]
     */
    IncomeDetailsResponse updateIncomeDetails(
            String applicationNumber,
            IncomeDetailsRequest request,
            String token);

}