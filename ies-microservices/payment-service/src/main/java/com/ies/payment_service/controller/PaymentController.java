package com.ies.payment_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ies.payment_service.dto.request.CompletePaymentRequest;
import com.ies.payment_service.dto.request.InitiatePaymentRequest;
import com.ies.payment_service.dto.response.ApiResponse;
import com.ies.payment_service.dto.response.PaymentResponse;
import com.ies.payment_service.dto.response.PaymentSummaryResponse;
import com.ies.payment_service.service.PaymentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST controller for handling payment-related operations.
 *
 * <p>
 * Provides endpoints for initiating payments, retrieving payment details,
 * completing payments, regenerating payment links, and retrieving payment
 * records.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * Initiates a new payment transaction for the specified application.
     *
     * @param request the {@link InitiatePaymentRequest} containing the
     *                application number for which the payment should be initiated
     * @return a {@link ResponseEntity} containing an {@link ApiResponse} with
     *         the created {@link PaymentResponse}
     */
    @PostMapping("/initiate")
    public ResponseEntity<ApiResponse<PaymentResponse>> initiatePayment(
            @Valid @RequestBody InitiatePaymentRequest request) {

        PaymentResponse response = paymentService.initiatePayment(
                request.getApplicationNumber());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Payment initiated successfully.",
                        response));
    }

    /**
     * Retrieves payment details using a unique payment token.
     *
     * @param paymentToken the unique token associated with the payment transaction
     * @return a {@link ResponseEntity} containing an {@link ApiResponse} with
     *         the {@link PaymentSummaryResponse} details
     */
    @GetMapping("/{paymentToken}")
    public ResponseEntity<ApiResponse<PaymentSummaryResponse>> getPayment(
            @PathVariable String paymentToken) {

        PaymentSummaryResponse response = paymentService.getPayment(
                paymentToken);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Payment details fetched successfully.",
                        response));
    }

    /**
     * Completes an ongoing payment transaction using the provided payment details.
     *
     * @param paymentToken the unique token associated with the payment transaction
     * @param request      the {@link CompletePaymentRequest} containing the
     *                      payment completion details
     * @return a {@link ResponseEntity} containing an {@link ApiResponse} with
     *         the completed {@link PaymentSummaryResponse}
     */
    @PostMapping("/{paymentToken}/complete")
    public ResponseEntity<ApiResponse<PaymentSummaryResponse>> completePayment(
            @PathVariable String paymentToken,
            @Valid @RequestBody CompletePaymentRequest request) {

        PaymentSummaryResponse response = paymentService.completePayment(
                paymentToken,
                request);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Payment completed successfully.",
                        response));
    }

    /**
     * Regenerates an expired or invalid payment link for an application.
     *
     * @param applicationNumber the unique application number associated with
     *                           the payment transaction
     * @return a {@link ResponseEntity} containing an {@link ApiResponse} with
     *         the regenerated {@link PaymentResponse}
     */
    @PostMapping("/{applicationNumber}/regenerate")
    public ResponseEntity<ApiResponse<PaymentResponse>> regeneratePaymentLink(
            @PathVariable String applicationNumber) {

        PaymentResponse response = paymentService.regeneratePaymentLink(
                applicationNumber);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Payment link regenerated successfully.",
                        response));
    }

    /**
     * Retrieves payment details associated with a specific application number.
     *
     * @param applicationNumber the unique application number associated with
     *                           the payment transaction
     * @return a {@link ResponseEntity} containing an {@link ApiResponse} with
     *         the {@link PaymentSummaryResponse} details
     */
    @GetMapping("/application/{applicationNumber}")
    public ResponseEntity<ApiResponse<PaymentSummaryResponse>> getPaymentByApplicationNumber(
            @PathVariable String applicationNumber) {

        PaymentSummaryResponse response = paymentService
                .getPaymentByApplicationNumber(applicationNumber);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Payment details fetched successfully.",
                        response));
    }

    /**
     * Retrieves all payment transactions available in the system.
     *
     * @return a {@link ResponseEntity} containing an {@link ApiResponse} with
     *         a list of {@link PaymentSummaryResponse} objects
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<PaymentSummaryResponse>>> getAllPayments() {

        List<PaymentSummaryResponse> response = paymentService.getAllPayments();

        return ResponseEntity.ok(
                ApiResponse.success(
                        "All payments fetched successfully.",
                        response));
    }
}