package com.ies.eligibility_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.ies.eligibility_service.dto.feign.ApplicationResponse;
import com.ies.eligibility_service.dto.feign.ApplicationSummaryResponse;
import com.ies.eligibility_service.dto.feign.UpdateApplicationStatusRequest;

/**
 * OpenFeign client interface facilitating secure service-to-service communication 
 * with the {@code application-service} microservice.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@FeignClient(name = "application-service")
public interface ApplicationFeignClient {

    /**
     * Retrieves a comprehensive summary of an application by its tracking number.
     *
     * @param applicationNumber   the application tracking number
     * @param authorizationHeader the bearer token passed in the request header
     * @return the {@link ApplicationSummaryResponse} containing application details
     */
    @GetMapping("/applications/{applicationNumber}/summary")
    ApplicationSummaryResponse getApplicationSummary(
            @PathVariable("applicationNumber") String applicationNumber,
            @RequestHeader("Authorization") String authorizationHeader);
 
    /**
     * Updates the lifecycle status of an application internally.
     *
     * @param applicationNumber   the application tracking number
     * @param request             the {@link UpdateApplicationStatusRequest} payload containing new status and remarks
     * @param authorizationHeader the bearer token passed in the request header
     * @return the updated {@link ApplicationResponse} record
     */
    @PutMapping("/applications/internal/status/{applicationNumber}")
    ApplicationResponse updateApplicationStatus(
            @PathVariable("applicationNumber") String applicationNumber,
            @RequestBody UpdateApplicationStatusRequest request,
            @RequestHeader("Authorization") String authorizationHeader);
}