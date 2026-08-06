package com.ies.payment_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.ies.payment_service.dto.feign.ApplicationSummaryResponse;
import com.ies.payment_service.dto.feign.ApplicationResponse;
import com.ies.payment_service.dto.feign.UpdateApplicationStatusRequest;

/**
 * OpenFeign client for communicating with the IES Application Service.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@FeignClient(name = "application-service")
public interface ApplicationFeignClient {

    /**
     * Retrieves an application summary by its application number.
     *
     * @param applicationNumber the unique application number
     * @return the {@link ApplicationSummaryResponse} containing application summary details
     */
    @GetMapping("/applications/internal/{applicationNumber}/summary")
    ApplicationSummaryResponse getApplicationSummary(
            @PathVariable("applicationNumber") String applicationNumber);

    /**
     * Updates the status of an application internally.
     *
     * @param applicationNumber the unique application number
     * @param request           the {@link UpdateApplicationStatusRequest} containing the new status
     * @return the updated {@link ApplicationResponse}
     */
    @PutMapping("/applications/internal/status/{applicationNumber}")
    ApplicationResponse updateApplicationStatus(
            @PathVariable("applicationNumber") String applicationNumber,
            @RequestBody UpdateApplicationStatusRequest request);

}