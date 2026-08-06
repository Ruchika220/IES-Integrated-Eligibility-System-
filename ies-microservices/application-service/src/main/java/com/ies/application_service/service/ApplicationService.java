package com.ies.application_service.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.ies.application_service.dto.request.CreateApplicationRequest;
import com.ies.application_service.dto.request.CreateManualApplicationRequest;
import com.ies.application_service.dto.request.UpdateApplicationRequest;
import com.ies.application_service.dto.request.UpdateApplicationStatusRequest;
import com.ies.application_service.dto.response.ApplicationResponse;
import com.ies.application_service.dto.response.ApplicationSummaryResponse;
import com.ies.application_service.enums.ApplicationStatus;

/**
 * Service interface for managing applications and their operations[cite: 56].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface ApplicationService {

    /**
     * Creates an application for a citizen[cite: 56].
     *
     * @param request the create application request payload[cite: 56]
     * @param token the security token[cite: 56]
     * @return the created application response[cite: 56]
     */
    ApplicationResponse createCitizenApplication(
            CreateApplicationRequest request,
            String token);

    /**
     * Creates an application manually by a worker[cite: 56].
     *
     * @param request the create manual application request payload[cite: 56]
     * @param token the security token[cite: 56]
     * @return the created application response[cite: 56]
     */
    ApplicationResponse createWorkerApplication(
            CreateManualApplicationRequest request,
            String token);

    /**
     * Retrieves the applications of the currently authenticated user[cite: 56].
     *
     * @param token the security token[cite: 56]
     * @return a list of application responses[cite: 56]
     */
    List<ApplicationResponse> getMyApplications(
            String token);

    /**
     * Retrieves an application by its application number[cite: 56].
     *
     * @param applicationNumber the application reference number[cite: 56]
     * @param token the security token[cite: 56]
     * @return the application response[cite: 56]
     */
    ApplicationResponse getApplication(
            String applicationNumber,
            String token);

    /**
     * Updates an existing application[cite: 56].
     *
     * @param applicationNumber the application reference number[cite: 56]
     * @param request the update application request payload[cite: 56]
     * @param token the security token[cite: 56]
     * @return the updated application response[cite: 56]
     */
    ApplicationResponse updateApplication(
            String applicationNumber,
            UpdateApplicationRequest request,
            String token);
    
    /**
     * Submits an application[cite: 56].
     *
     * @param applicationNumber the application reference number[cite: 56]
     * @param token the security token[cite: 56]
     * @return the submitted application response[cite: 56]
     */
    ApplicationResponse submitApplication(
            String applicationNumber,
            String token);
    
    /**
     * Retrieves a paginated list of all applications[cite: 56].
     *
     * @param page the page number[cite: 56]
     * @param size the page size[cite: 56]
     * @return a page of application responses[cite: 56]
     */
    Page<ApplicationResponse> getAllApplications(
            int page,
            int size);
    
    /**
     * Retrieves a paginated list of applications filtered by status[cite: 56].
     *
     * @param status the application status[cite: 56]
     * @param page the page number[cite: 56]
     * @param size the page size[cite: 56]
     * @return a page of application responses[cite: 56]
     */
    Page<ApplicationResponse> getApplicationsByStatus(
            ApplicationStatus status,
            int page,
            int size);
    
    /**
     * Retrieves applications associated with a specific citizen ID[cite: 56].
     *
     * @param citizenId the citizen identifier[cite: 56]
     * @return a list of application responses[cite: 56]
     */
    List<ApplicationResponse> getApplicationsByCitizen(
            Long citizenId);
    
    /**
     * Deletes an application[cite: 56].
     *
     * @param applicationNumber the application reference number[cite: 56]
     * @param token the security token[cite: 56]
     */
    void deleteApplication(
            String applicationNumber,
            String token);
    
    /**
     * Retrieves a comprehensive summary of an application[cite: 56].
     *
     * @param applicationNumber the application reference number[cite: 56]
     * @param token the security token[cite: 56]
     * @return the application summary response[cite: 56]
     */
    ApplicationSummaryResponse getApplicationSummary(
            String applicationNumber,
            String token);
    
    /**
     * Retrieves an internal comprehensive summary of an application[cite: 56].
     *
     * @param applicationNumber the application reference number[cite: 56]
     * @return the application summary response[cite: 56]
     */
    ApplicationSummaryResponse getInternalApplicationSummary(
            String applicationNumber);
    
    /**
     * Updates the status of an application[cite: 56].
     *
     * @param applicationNumber the application reference number[cite: 56]
     * @param request the update application status request payload[cite: 56]
     * @param token the security token[cite: 56]
     * @return the updated application response[cite: 56]
     */
    ApplicationResponse updateApplicationStatus(
            String applicationNumber,
            UpdateApplicationStatusRequest request,
            String token);
    
    /**
     * Updates the status of an application internally[cite: 56].
     *
     * @param applicationNumber the application reference number[cite: 56]
     * @param request the update application status request payload[cite: 56]
     * @return the updated application response[cite: 56]
     */
    ApplicationResponse updateInternalApplicationStatus(
            String applicationNumber,
            UpdateApplicationStatusRequest request);
}