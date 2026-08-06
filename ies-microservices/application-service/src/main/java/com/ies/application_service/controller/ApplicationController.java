package com.ies.application_service.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ies.application_service.dto.request.CreateApplicationRequest;
import com.ies.application_service.dto.request.CreateManualApplicationRequest;
import com.ies.application_service.dto.request.UpdateApplicationRequest;
import com.ies.application_service.dto.request.UpdateApplicationStatusRequest;
import com.ies.application_service.dto.response.ApplicationResponse;
import com.ies.application_service.dto.response.ApplicationSummaryResponse;
import com.ies.application_service.enums.ApplicationStatus;
import com.ies.application_service.service.ApplicationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST controller for managing application lifecycle operations, 
 * submissions, status tracking, and retrievals.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@RestController
@RequestMapping("/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    /**
     * Creates a new citizen application.
     *
     * @param authHeader the authorization bearer token header
     * @param request the application creation payload
     * @return the created application response
     */
    @PostMapping
    public ResponseEntity<ApplicationResponse> createCitizenApplication(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody CreateApplicationRequest request) {

        String token = authHeader.substring(7);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.createCitizenApplication(request, token));
    }

    /**
     * Creates a manual application (by case worker or admin).
     *
     * @param authHeader the authorization bearer token header
     * @param request the manual application payload
     * @return the created application response
     */
    @PostMapping("/manual")
    public ResponseEntity<ApplicationResponse> createWorkerApplication(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody CreateManualApplicationRequest request) {

        String token = authHeader.substring(7);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.createWorkerApplication(request, token));
    }

    /**
     * Retrieves all applications belonging to the current user.
     *
     * @param authHeader the authorization bearer token header
     * @return list of application responses
     */
    @GetMapping("/my")
    public ResponseEntity<List<ApplicationResponse>> getMyApplications(
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.substring(7);

        return ResponseEntity.ok(
                applicationService.getMyApplications(token));

    }

    /**
     * Retrieves a specific application by its application number.
     *
     * @param authHeader the authorization bearer token header
     * @param applicationNumber the application identifier
     * @return the application response
     */
    @GetMapping("/{applicationNumber}")
    public ResponseEntity<ApplicationResponse> getApplication(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable String applicationNumber) {

        String token = authHeader.substring(7);

        return ResponseEntity.ok(
                applicationService.getApplication(applicationNumber, token));

    }
    
    /**
     * Updates an existing application.
     *
     * @param authHeader the authorization bearer token header
     * @param applicationNumber the application identifier
     * @param request the update payload
     * @return the updated application response
     */
    @PutMapping("/{applicationNumber}")
    public ResponseEntity<ApplicationResponse> updateApplication(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable String applicationNumber,
            @Valid @RequestBody UpdateApplicationRequest request) {

        String token = authHeader.substring(7);

        return ResponseEntity.ok(
                applicationService.updateApplication(
                        applicationNumber,
                        request,
                        token));

    }
    
    /**
     * Submits an application for processing.
     *
     * @param applicationNumber the application identifier
     * @param authHeader the authorization bearer token header
     * @return the submitted application response
     */
    @PostMapping("/{applicationNumber}/submit")
    public ResponseEntity<ApplicationResponse> submitApplication(
            @PathVariable String applicationNumber,
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.substring(7);

        return ResponseEntity.ok(
                applicationService.submitApplication(
                        applicationNumber,
                        token));
    }
    
    /**
     * Retrieves an application summary.
     *
     * @param applicationNumber the application identifier
     * @param authHeader the authorization bearer token header
     * @return the application summary response
     */
    @GetMapping("/{applicationNumber}/summary")
    @PreAuthorize("hasRole('CASE_WORKER') or hasRole('ADMIN') or hasRole('CITIZEN')")
    public ResponseEntity<ApplicationSummaryResponse> getApplicationSummary(
            @PathVariable String applicationNumber,
            @RequestHeader("Authorization") String authHeader){
    	
    		String token = authHeader.substring(7);

        return ResponseEntity.ok(
                applicationService.getApplicationSummary(
                        applicationNumber,
                        token));
    }
    
    /**
     * Retrieves a paginated list of all applications.
     *
     * @param page the page number
     * @param size the page size
     * @return a page of application responses
     */
    @GetMapping
    public ResponseEntity<Page<ApplicationResponse>> getAllApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                applicationService.getAllApplications(page, size));
    }
    
    /**
     * Retrieves applications filtered by status.
     *
     * @param status the application status
     * @param page the page number
     * @param size the page size
     * @return a page of application responses
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('CASE_WORKER') or hasRole('ADMIN')")
    public ResponseEntity<Page<ApplicationResponse>> getApplicationsByStatus(
            @PathVariable ApplicationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                applicationService.getApplicationsByStatus(
                        status,
                        page,
                        size));
    }
    
    /**
     * Retrieves applications filtered by citizen ID.
     *
     * @param citizenId the citizen identifier
     * @return list of application responses
     */
    @GetMapping("/citizen/{citizenId}")
    @PreAuthorize("hasRole('CASE_WORKER') or hasRole('ADMIN')")
    public ResponseEntity<List<ApplicationResponse>> getApplicationsByCitizen(
            @PathVariable Long citizenId) {

        return ResponseEntity.ok(
                applicationService.getApplicationsByCitizen(citizenId));
    }
    
    /**
     * Deletes an application by its number.
     *
     * @param applicationNumber the application identifier
     * @param authHeader the authorization bearer token header
     * @return no content response
     */
    @DeleteMapping("/{applicationNumber}")
    public ResponseEntity<Void> deleteApplication(
            @PathVariable String applicationNumber,
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.substring(7);

        applicationService.deleteApplication(
                applicationNumber,
                token);

        return ResponseEntity.noContent().build();
    }
    
    /**
     * Internal endpoint to update application status.
     *
     * @param applicationNumber the application identifier
     * @param request the status update payload
     * @return the updated application response
     */
    @PutMapping("/internal/status/{applicationNumber}")
    public ResponseEntity<ApplicationResponse> updateApplicationStatus(
            @PathVariable String applicationNumber,
            @Valid @RequestBody UpdateApplicationStatusRequest request) {

        return ResponseEntity.ok(
                applicationService.updateInternalApplicationStatus(
                        applicationNumber,
                        request));
    }
    
    /**
     * Internal endpoint to retrieve an application summary.
     *
     * @param applicationNumber the application identifier
     * @return the application summary response
     */
    @GetMapping("/internal/{applicationNumber}/summary")
    public ResponseEntity<ApplicationSummaryResponse> getInternalApplicationSummary(
            @PathVariable String applicationNumber) {

        return ResponseEntity.ok(
                applicationService.getInternalApplicationSummary(applicationNumber));
    }
}