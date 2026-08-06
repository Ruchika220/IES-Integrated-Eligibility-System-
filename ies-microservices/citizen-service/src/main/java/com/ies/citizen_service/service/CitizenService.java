package com.ies.citizen_service.service;

import java.util.List;
import java.util.UUID;

import com.ies.citizen_service.dto.CitizenRequest;
import com.ies.citizen_service.dto.CitizenResponse;

/**
 * Business service interface defining core operations for citizen profile management, 
 * registration processing, and identifier lookups.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface CitizenService {

    /**
     * Retrieves a citizen profile by its internal database primary key ID.
     *
     * @param id the internal database ID
     * @return a {@link CitizenResponse} carrying profile details
     */
    CitizenResponse getCitizenById(Long id);

    /**
     * Retrieves a complete list of all registered citizen profiles.
     *
     * @return a list of {@link CitizenResponse} objects
     */
    List<CitizenResponse> getAllCitizens();

    /**
     * Retrieves the profile of the currently logged-in citizen extracted from their auth token.
     *
     * @param token the JWT bearer authorization token
     * @return the citizen's {@link CitizenResponse} profile
     */
    CitizenResponse getLoggedInCitizen(String token);

    /**
     * Handles public self-registration requests submitted by citizens.
     *
     * @param request the {@link CitizenRequest} payload containing registration particulars
     * @return the created {@link CitizenResponse} record
     */
    CitizenResponse selfRegisterCitizen(CitizenRequest request);

    /**
     * Handles offline registration requests executed by administrative case workers.
     *
     * @param request the {@link CitizenRequest} payload containing registration particulars
     * @param token   the authorization bearer token of the case worker
     * @return the created {@link CitizenResponse} record
     */
    CitizenResponse registerCitizenByCaseWorker(CitizenRequest request, String token);

    /**
     * Retrieves a citizen profile associated with a specific user account UUID.
     *
     * @param userId the user account UUID
     * @return a {@link CitizenResponse} carrying profile details
     */
    CitizenResponse getCitizenByUserId(UUID userId);

    /**
     * Retrieves a citizen profile using their unique registration tracking citizen number.
     *
     * @param citizenNumber the system-assigned citizen number
     * @return a {@link CitizenResponse} carrying profile details
     */
    CitizenResponse getCitizenByCitizenNumber(String citizenNumber);
}