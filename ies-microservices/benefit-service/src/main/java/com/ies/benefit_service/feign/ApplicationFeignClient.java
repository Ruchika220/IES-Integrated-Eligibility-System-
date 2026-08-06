package com.ies.benefit_service.feign;

import org.springframework.cloud.openfeign.FeignClient;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import com.ies.benefit_service.dto.feign.ApplicationResponse;
import com.ies.benefit_service.dto.feign.ApplicationSummaryResponse;
import com.ies.benefit_service.dto.feign.UpdateApplicationStatusRequest;

/**
 * OpenFeign client for communicating with the application-service microservice.[cite: 7]
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@FeignClient(name = "application-service")
public interface ApplicationFeignClient {

    /**
     * Retrieves application summary details by application number.[cite: 7]
     *
     * @param applicationNumber the unique application number[cite: 7]
     * @param authHeader        the authorization bearer token header[cite: 7]
     * @return an {@link ApplicationSummaryResponse} containing application details[cite: 7]
     */
    @GetMapping("/applications/{applicationNumber}/summary")
    ApplicationSummaryResponse getApplicationSummary(
            @PathVariable String applicationNumber,
            @RequestHeader("Authorization") String authHeader);

    /**
     * Updates the status of an application internally.[cite: 7]
     *
     * @param applicationNumber the unique application number[cite: 7]
     * @param authHeader        the update application status request payload[cite: 7]
     */
    @PutMapping("/applications/internal/status/{applicationNumber}")
    void updateApplicationStatus(
            @PathVariable String applicationNumber,
            @RequestBody UpdateApplicationStatusRequest authHeader);
    
    @GetMapping("/applications/status/{status}")
    com.ies.benefit_service.dto.feign.PageResponse<ApplicationResponse> getApplicationsByStatus(
            @PathVariable("status") String status,
            @RequestParam("page") int page,
            @RequestParam("size") int size,
            @RequestHeader("Authorization") String authHeader);

}