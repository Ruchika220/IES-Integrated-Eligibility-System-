package com.ies.application_service.service;

import java.util.List;

import com.ies.application_service.dto.request.KidDetailsRequest;
import com.ies.application_service.dto.response.KidDetailsResponse;

/**
 * Service interface for managing kid details associated with applications[cite: 61].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface KidDetailsService {

    /**
     * Adds a kid record to an application[cite: 61].
     *
     * @param applicationNumber the application reference number[cite: 61]
     * @param request the kid details request payload[cite: 61]
     * @param token the security token[cite: 61]
     * @return the kid details response[cite: 61]
     */
    KidDetailsResponse addKid(
            String applicationNumber,
            KidDetailsRequest request,
            String token);

    /**
     * Retrieves the list of kids associated with an application[cite: 61].
     *
     * @param applicationNumber the application reference number[cite: 61]
     * @param token the security token[cite: 61]
     * @return a list of kid details responses[cite: 61]
     */
    List<KidDetailsResponse> getKids(
            String applicationNumber,
            String token);

    /**
     * Updates an existing kid record for an application[cite: 61].
     *
     * @param applicationNumber the application reference number[cite: 61]
     * @param kidId the kid record identifier[cite: 61]
     * @param request the kid details request payload[cite: 61]
     * @param token the security token[cite: 61]
     * @return the updated kid details response[cite: 61]
     */
    KidDetailsResponse updateKid(
            String applicationNumber,
            Long kidId,
            KidDetailsRequest request,
            String token);

    /**
     * Deletes a kid record from an application[cite: 61].
     *
     * @param applicationNumber the application reference number[cite: 61]
     * @param kidId the kid record identifier[cite: 61]
     * @param token the security token[cite: 61]
     */
    void deleteKid(
            String applicationNumber,
            Long kidId,
            String token);

}