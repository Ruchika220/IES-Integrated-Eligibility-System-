package com.bank.bank_service.service;

import com.bank.bank_service.dto.request.RegisterUpiRequest;
import com.bank.bank_service.dto.request.SetUpiPinRequest;
import com.bank.bank_service.dto.request.UpiPaymentRequest;
import com.bank.bank_service.dto.response.UpiPaymentResponse;
import com.bank.bank_service.dto.response.UpiResponse;

/**
 * Service interface for managing UPI account registration, PIN setup, and payments[cite: 42].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
public interface UpiService {

    /**
     * Registers a new UPI ID[cite: 42].
     *
     * @param request the UPI registration details[cite: 42]
     * @return the UPI response details[cite: 42]
     */
    UpiResponse register(RegisterUpiRequest request);

    /**
     * Sets or updates the UPI PIN[cite: 42].
     *
     * @param request the UPI PIN configuration details[cite: 42]
     * @return the UPI response details[cite: 42]
     */
    UpiResponse setPin(SetUpiPinRequest request);

    /**
     * Retrieves UPI details by UPI ID[cite: 42].
     *
     * @param upiId the UPI identifier[cite: 42]
     * @return the UPI response details[cite: 42]
     */
    UpiResponse getByUpiId(String upiId);
    
    /**
     * Executes a payment via UPI[cite: 42].
     *
     * @param request the UPI payment request details[cite: 42]
     * @return the UPI payment response details[cite: 42]
     */
    UpiPaymentResponse pay(UpiPaymentRequest request);
}