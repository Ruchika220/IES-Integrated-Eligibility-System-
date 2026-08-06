package com.ies.application_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ies.application_service.dto.request.BankDetailsRequest;
import com.ies.application_service.dto.response.BankDetailsResponse;
import com.ies.application_service.service.BankDetailsService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST controller for handling bank details associated with an application.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@RestController
@RequestMapping("/applications/{applicationNumber}/bank")
@RequiredArgsConstructor
public class BankDetailsController {

    private final BankDetailsService bankDetailsService;

    /**
     * Adds bank details to an application.
     *
     * @param applicationNumber the application identifier
     * @param authHeader the authorization bearer token header
     * @param request the bank details creation payload
     * @return the created bank details response
     */
    @PostMapping
    public ResponseEntity<BankDetailsResponse> addBankDetails(
            @PathVariable String applicationNumber,
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody BankDetailsRequest request) {

        String token = authHeader.substring(7);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bankDetailsService.addBankDetails(
                        applicationNumber,
                        request,
                        token));
    }

    /**
     * Retrieves bank details for an application.
     *
     * @param applicationNumber the application identifier
     * @param authHeader the authorization bearer token header
     * @return the bank details response
     */
    @GetMapping
    public ResponseEntity<BankDetailsResponse> getBankDetails(
            @PathVariable String applicationNumber,
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.substring(7);

        return ResponseEntity.ok(
                bankDetailsService.getBankDetails(
                        applicationNumber,
                        token));
    }

    /**
     * Updates bank details for an application.
     *
     * @param applicationNumber the application identifier
     * @param authHeader the authorization bearer token header
     * @param request the bank details update payload
     * @return the updated bank details response
     */
    @PutMapping
    public ResponseEntity<BankDetailsResponse> updateBankDetails(
            @PathVariable String applicationNumber,
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody BankDetailsRequest request) {

        String token = authHeader.substring(7);

        return ResponseEntity.ok(
                bankDetailsService.updateBankDetails(
                        applicationNumber,
                        request,
                        token));
    }

}