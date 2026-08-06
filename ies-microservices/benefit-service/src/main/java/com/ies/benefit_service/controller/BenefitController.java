package com.ies.benefit_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ies.benefit_service.dto.BenefitResponse;
import com.ies.benefit_service.dto.BulkDisburseResponse;
import com.ies.benefit_service.dto.DisburseBenefitRequest;
import com.ies.benefit_service.service.BenefitService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST controller for handling benefit disbursement operations.
 *
 * <p>
 * This controller provides endpoints for disbursing benefits for approved
 * applications, retrieving benefit disbursement details for a specific
 * application, and processing all benefits that are due for disbursement.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@RestController
@RequestMapping("/benefits")
@RequiredArgsConstructor
public class BenefitController {

    private final BenefitService benefitService;

    /**
     * Disburses a benefit for an approved application.
     *
     * <p>
     * The request is validated before being passed to the benefit service.
     * The authorization header is forwarded to the service for authentication
     * and authorization purposes.
     * </p>
     *
     * @param request    the {@link DisburseBenefitRequest} containing the
     *                   application details required for disbursement
     * @param authHeader the authorization bearer token header
     * @return a {@link ResponseEntity} containing the created
     *         {@link BenefitResponse}
     */
    @PostMapping("/disburse")
    public ResponseEntity<BenefitResponse> disburseBenefit(
            @Valid @RequestBody DisburseBenefitRequest request,
            @RequestHeader("Authorization") String authHeader) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        benefitService.disburseBenefit(
                                request,
                                authHeader));
    }

    /**
     * Retrieves benefit disbursement details for a specific application.
     *
     * @param applicationNumber the application reference number
     * @return a {@link ResponseEntity} containing the
     *         {@link BenefitResponse} for the specified application
     */
    @GetMapping("/application/{applicationNumber}")
    public ResponseEntity<BenefitResponse> getBenefitByApplicationNumber(
            @PathVariable String applicationNumber) {

        return ResponseEntity.ok(
                benefitService.getBenefitByApplicationNumber(
                        applicationNumber));
    }

    /**
     * Disburses all benefits that are currently due for payment.
     *
     * <p>
     * The authorization header is forwarded to the benefit service, which
     * identifies eligible applications and processes their benefit
     * disbursements in bulk.
     * </p>
     *
     * @param authHeader the authorization bearer token header
     * @return a {@link ResponseEntity} containing a
     *         {@link BulkDisburseResponse} with the results of the bulk
     *         disbursement operation
     */
    @PostMapping("/disburse-due")
    public ResponseEntity<BulkDisburseResponse> disburseDueBenefits(
            @RequestHeader("Authorization") String authHeader) {

        return ResponseEntity.ok(
                benefitService.disburseDueBenefits(
                        authHeader));
    }
    
    /**
     * Retrieves all benefit transactions.
     *
     * @return a {@link ResponseEntity} containing a list of all
     *         {@link BenefitResponse} records
     */
    @GetMapping
    public ResponseEntity<List<BenefitResponse>> getAllBenefits() {
        return ResponseEntity.ok(benefitService.getAllBenefits());
    }
}