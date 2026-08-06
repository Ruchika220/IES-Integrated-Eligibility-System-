package com.ies.application_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.ies.application_service.dto.feign.ApiResponse;
import com.ies.application_service.dto.feign.InitiatePaymentRequest;
import com.ies.application_service.dto.feign.PaymentResponse;

/**
 * Feign client interface for communicating with the payment service[cite: 39].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@FeignClient(name = "payment-service")
public interface PaymentFeignClient {

    /**
     * Initiates a payment process[cite: 39].
     *
     * @param request the initiate payment request payload[cite: 39]
     * @return the API response containing payment details[cite: 39]
     */
    @PostMapping("/payments/initiate")
    ApiResponse<PaymentResponse> initiatePayment(
            @RequestBody InitiatePaymentRequest request);

}