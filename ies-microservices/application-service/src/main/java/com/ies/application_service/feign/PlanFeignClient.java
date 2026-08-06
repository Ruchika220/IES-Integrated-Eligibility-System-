package com.ies.application_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.ies.application_service.dto.feign.PlanResponse;

/**
 * Feign client interface for communicating with the plan service[cite: 40].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@FeignClient(name = "plan-service")
public interface PlanFeignClient {

	/**
	 * Internal endpoint to retrieve plan details by ID[cite: 40].
	 *
	 * @param id the plan identifier[cite: 40]
	 * @return the plan response[cite: 40]
	 */
	@GetMapping("/plans/internal/{id}")
	PlanResponse getInternalPlanById(
	        @PathVariable("id") Long id);

}