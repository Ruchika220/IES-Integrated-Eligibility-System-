package com.ies.application_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ies.application_service.dto.request.EducationDetailsRequest;
import com.ies.application_service.dto.response.EducationDetailsResponse;
import com.ies.application_service.service.EducationDetailsService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST controller for handling education details associated with an application.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@RestController
@RequestMapping("/applications/{applicationNumber}/education")
@RequiredArgsConstructor
public class EducationDetailsController {

    private final EducationDetailsService educationDetailsService;

    /**
     * Adds education details to an application.
     *
     * @param applicationNumber the application identifier
     * @param authHeader the authorization bearer token header
     * @param request the education details payload
     * @return the created education details response
     */
    @PostMapping
    public ResponseEntity<EducationDetailsResponse> addEducationDetails(
            @PathVariable String applicationNumber,
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody EducationDetailsRequest request) {

        String token = authHeader.substring(7);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(educationDetailsService.addEducationDetails(
                        applicationNumber,
                        request,
                        token));
    }

    /**
     * Retrieves education details for an application.
     *
     * @param applicationNumber the application identifier
     * @param authHeader the authorization bearer token header
     * @return the education details response
     */
    @GetMapping
    public ResponseEntity<EducationDetailsResponse> getEducationDetails(
            @PathVariable String applicationNumber,
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.substring(7);

        return ResponseEntity.ok(
                educationDetailsService.getEducationDetails(
                        applicationNumber,
                        token));
    }

    /**
     * Updates education details for an application.
     *
     * @param applicationNumber the application identifier
     * @param authHeader the authorization bearer token header
     * @param request the education details update payload
     * @return the updated education details response
     */
    @PutMapping
    public ResponseEntity<EducationDetailsResponse> updateEducationDetails(
            @PathVariable String applicationNumber,
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody EducationDetailsRequest request) {

        String token = authHeader.substring(7);

        return ResponseEntity.ok(
                educationDetailsService.updateEducationDetails(
                        applicationNumber,
                        request,
                        token));
    }
}