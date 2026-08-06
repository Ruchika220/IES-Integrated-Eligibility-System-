package com.ies.report_service.feign;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.ies.report_service.dto.feign.PlanResponse;

/**
 * Feign client used to communicate with the plan-service.
 * <p>
 * Provides access to plan information required for generating reports.
 * </p>
 * 
 * @author IES
 * @version 1.0
 * @since 2026
 */
@FeignClient(name = "plan-service")
public interface PlanFeignClient {

    /**
     * Retrieves all available plans from the plan-service.
     *
     * @return list containing plan information
     */
    @GetMapping("/plans")
    List<PlanResponse> getAllPlans();
}