package com.ies.report_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.ies.report_service.dto.feign.ApplicationResponse;
import com.ies.report_service.dto.feign.PageResponse;

/**
 * Feign client used to communicate with the application-service.
 * <p>
 * Provides access to application data required by the report-service.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@FeignClient(name = "application-service")
public interface ApplicationFeignClient {

    /**
     * Retrieves a paginated list of applications from the application-service.
     *
     * @param page page number to retrieve
     * @param size number of applications to retrieve per page
     * @return paginated response containing application details
     */
    @GetMapping("/applications")
    PageResponse<ApplicationResponse> getAllApplications(
            @RequestParam("page") int page,
            @RequestParam("size") int size);
}