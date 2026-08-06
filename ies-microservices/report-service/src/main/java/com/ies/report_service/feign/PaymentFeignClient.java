package com.ies.report_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.ies.report_service.dto.feign.ApiResponse;
import com.ies.report_service.dto.feign.PaymentSummaryResponse;

/**
 * Feign client used to communicate with the payment-service.
 * <p>
 * Provides access to payment information associated with applications.
 * </p>
 * 
 * @author IES
 * @version 1.0
 * @since 2026
 */
@FeignClient(name = "payment-service")
public interface PaymentFeignClient {

    /**
     * Retrieves payment information for the specified application.
     *
     * @param applicationNumber unique application number
     * @return API response containing payment summary information
     */
    @GetMapping("/payments/application/{applicationNumber}")
    ApiResponse<PaymentSummaryResponse> getByApplicationNumber(
            @PathVariable("applicationNumber") String applicationNumber);
}