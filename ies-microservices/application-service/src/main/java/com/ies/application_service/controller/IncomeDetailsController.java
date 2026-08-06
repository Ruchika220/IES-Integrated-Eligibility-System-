package com.ies.application_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ies.application_service.dto.request.IncomeDetailsRequest;
import com.ies.application_service.dto.response.IncomeDetailsResponse;
import com.ies.application_service.service.IncomeDetailsService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST controller for handling income details associated with an application.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@RestController
@RequestMapping("/applications/{applicationNumber}/income")
@RequiredArgsConstructor
public class IncomeDetailsController {

    private final IncomeDetailsService incomeDetailsService;

    /**
     * Adds income details to an application.
     *
     * @param applicationNumber the application identifier
     * @param authHeader the authorization bearer token header
     * @param request the income details payload
     * @return the created income details response
     */
    @PostMapping
    public ResponseEntity<IncomeDetailsResponse> addIncomeDetails(
            @PathVariable String applicationNumber,
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody IncomeDetailsRequest request) {

        String token = authHeader.substring(7);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(incomeDetailsService.addIncomeDetails(
                        applicationNumber,
                        request,
                        token));
    }

    /**
     * Retrieves income details for an application.
     *
     * @param applicationNumber the application identifier
     * @param authHeader the authorization bearer token header
     * @return the income details response
     */
    @GetMapping
    public ResponseEntity<IncomeDetailsResponse> getIncomeDetails(
            @PathVariable String applicationNumber,
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.substring(7);

        return ResponseEntity.ok(
                incomeDetailsService.getIncomeDetails(
                        applicationNumber,
                        token));
    }

    /**
     * Updates income details for an application.
     *
     * @param applicationNumber the application identifier
     * @param authHeader the authorization bearer token header
     * @param request the income details update payload
     * @return the updated income details response
     */
    @PutMapping
    public ResponseEntity<IncomeDetailsResponse> updateIncomeDetails(
            @PathVariable String applicationNumber,
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody IncomeDetailsRequest request) {

        String token = authHeader.substring(7);

        return ResponseEntity.ok(
                incomeDetailsService.updateIncomeDetails(
                        applicationNumber,
                        request,
                        token));
    }

}