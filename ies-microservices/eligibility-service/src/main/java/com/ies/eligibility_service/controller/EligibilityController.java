package com.ies.eligibility_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ies.eligibility_service.dto.EligibilityRequest;
import com.ies.eligibility_service.dto.EligibilityResponse;
import com.ies.eligibility_service.service.EligibilityService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST Controller exposing endpoints for welfare benefit eligibility evaluation 
 * and retrieval by application number or internal ID.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@RestController
@RequestMapping("/eligibility")
@RequiredArgsConstructor
@Validated
public class EligibilityController {

    /**
     * Business service layer component handling eligibility determination routines.
     */
    private final EligibilityService eligibilityService;

    /**
     * Evaluates benefit eligibility for an application.
     *
     * @param request             the validated {@link EligibilityRequest} payload containing application details
     * @param authorizationHeader the bearer token passed in the request header
     * @return a {@link ResponseEntity} wrapping the created {@link EligibilityResponse} with an HTTP 201 Created status
     */
    @PostMapping("/evaluate")
    public ResponseEntity<EligibilityResponse> evaluate(
            @Valid @RequestBody EligibilityRequest request,
            @RequestHeader("Authorization") String authorizationHeader) {

        request.setAuthorizationHeader(authorizationHeader);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(eligibilityService.evaluate(request));
    }

    /**
     * Retrieves an eligibility result record by its tracking application number.
     *
     * @param applicationNumber the application tracking number string
     * @return a {@link ResponseEntity} wrapping the matching {@link EligibilityResponse}
     */
    @GetMapping("/application/{applicationNumber}")
    public ResponseEntity<EligibilityResponse> getByApplicationNumber(
            @PathVariable String applicationNumber) {

        return ResponseEntity.ok(
                eligibilityService.getResult(applicationNumber));
    }

    /**
     * Retrieves an eligibility result record by its internal database primary key identifier.
     *
     * @param applicationId the internal database ID of the eligibility record
     * @return a {@link ResponseEntity} wrapping the matching {@link EligibilityResponse}
     */
    @GetMapping("/{applicationId}")
    public ResponseEntity<EligibilityResponse> getByApplicationId(
            @PathVariable Long applicationId) {

        return ResponseEntity.ok(
                eligibilityService.getResult(applicationId));
    }
}