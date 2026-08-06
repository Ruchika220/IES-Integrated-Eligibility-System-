package com.ies.report_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.ies.report_service.dto.feign.BenefitResponse;

/**
 * Feign client used to communicate with the benefit-service.
 * <p>
 * Provides access to benefit information associated with applications.
 * </p>
 * 
 * @author IES
 * @version 1.0
 * @since 2026
 */
@FeignClient(name = "benefit-service")
public interface BenefitFeignClient {

    /**
     * Retrieves benefit information for the specified application.
     *
     * @param applicationNumber unique application number
     * @return benefit information associated with the application
     */
    @GetMapping("/benefits/application/{applicationNumber}")
    BenefitResponse getByApplicationNumber(
            @PathVariable("applicationNumber") String applicationNumber);
}