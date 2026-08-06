package com.bank.bank_service.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bank.bank_service.dto.request.RegisterUpiRequest;
import com.bank.bank_service.dto.request.SetUpiPinRequest;
import com.bank.bank_service.dto.request.UpiPaymentRequest;
import com.bank.bank_service.dto.response.UpiPaymentResponse;
import com.bank.bank_service.dto.response.UpiResponse;
import com.bank.bank_service.service.UpiService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST controller for managing UPI registrations, PIN configurations, and payments.
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
@RestController
@RequestMapping("/upi")
@RequiredArgsConstructor
public class UpiController {

    private final UpiService upiService;

    /**
     * Registers a new UPI ID for an account.
     *
     * @param request the UPI registration details
     * @return the UPI response details
     */
    @PostMapping("/register")
    public UpiResponse register(
            @Valid @RequestBody RegisterUpiRequest request) {

        return upiService.register(request);
    }

    /**
     * Sets or updates the UPI PIN.
     *
     * @param request the UPI PIN configuration details
     * @return the UPI response details
     */
    @PostMapping("/set-pin")
    public UpiResponse setPin(
            @Valid @RequestBody SetUpiPinRequest request) {

        return upiService.setPin(request);
    }

    /**
     * Retrieves UPI details by UPI ID.
     *
     * @param upiId the UPI identifier
     * @return the UPI response details
     */
    @GetMapping("/{upiId}")
    public UpiResponse getByUpiId(
            @PathVariable String upiId) {

        return upiService.getByUpiId(upiId);
    }

    /**
     * Executes a payment transaction via UPI.
     *
     * @param request the UPI payment request details
     * @return the UPI payment response details
     */
    @PostMapping("/pay")
    public UpiPaymentResponse pay(
            @Valid @RequestBody UpiPaymentRequest request) {

        return upiService.pay(request);
    }
}