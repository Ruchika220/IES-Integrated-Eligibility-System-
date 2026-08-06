package com.ies.report_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.ies.report_service.dto.feign.EligibilityResponse;

/**
 * Feign client used to communicate with the eligibility-service.
 * <p>
 * Provides access to eligibility assessment information associated with
 * applications.
 * </p>
 * 
 * @author IES
 * @version 1.0
 * @since 2026
 */
@FeignClient(name = "eligibility-service")
public interface EligibilityFeignClient {

    /**
     * Retrieves eligibility information for the specified application.
     *
     * @param applicationNumber unique application number
     * @return eligibility information associated with the application
     */
    @GetMapping("/eligibility/application/{applicationNumber}")
    EligibilityResponse getByApplicationNumber(
            @PathVariable("applicationNumber") String applicationNumber);
}