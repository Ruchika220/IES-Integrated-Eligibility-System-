package com.ies.application_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ies.application_service.dto.request.FamilyDetailsRequest;
import com.ies.application_service.dto.response.FamilyDetailsResponse;
import com.ies.application_service.service.FamilyDetailsService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST controller for handling family details associated with an application.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@RestController
@RequestMapping("/applications/{applicationNumber}/family")
@RequiredArgsConstructor
public class FamilyDetailsController {

    private final FamilyDetailsService familyDetailsService;

    /**
     * Adds family details to an application.
     *
     * @param applicationNumber the application identifier
     * @param authHeader the authorization bearer token header
     * @param request the family details payload
     * @return the created family details response
     */
    @PostMapping
    public ResponseEntity<FamilyDetailsResponse> addFamilyDetails(
            @PathVariable String applicationNumber,
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody FamilyDetailsRequest request) {

        String token = authHeader.substring(7);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(familyDetailsService.addFamilyDetails(
                        applicationNumber,
                        request,
                        token));
    }

    /**
     * Retrieves family details for an application.
     *
     * @param applicationNumber the application identifier
     * @param authHeader the authorization bearer token header
     * @return the family details response
     */
    @GetMapping
    public ResponseEntity<FamilyDetailsResponse> getFamilyDetails(
            @PathVariable String applicationNumber,
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.substring(7);

        return ResponseEntity.ok(
                familyDetailsService.getFamilyDetails(
                        applicationNumber,
                        token));
    }

    /**
     * Updates family details for an application.
     *
     * @param applicationNumber the application identifier
     * @param authHeader the authorization bearer token header
     * @param request the family details update payload
     * @return the updated family details response
     */
    @PutMapping
    public ResponseEntity<FamilyDetailsResponse> updateFamilyDetails(
            @PathVariable String applicationNumber,
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody FamilyDetailsRequest request) {

        String token = authHeader.substring(7);

        return ResponseEntity.ok(
                familyDetailsService.updateFamilyDetails(
                        applicationNumber,
                        request,
                        token));
    }
}