package com.ies.application_service.mapper;

import org.springframework.stereotype.Component;

import com.ies.application_service.dto.feign.CitizenResponse;
import com.ies.application_service.dto.feign.PlanResponse;
import com.ies.application_service.dto.response.ApplicationResponse;
import com.ies.application_service.entity.Application;

/**
 * Mapper component for converting Application entities to Application responses[cite: 43].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Component
public class ApplicationMapper {

	/**
	 * Converts an Application entity along with citizen and plan responses into an ApplicationResponse[cite: 43].
	 *
	 * @param application the application entity[cite: 43]
	 * @param citizen the citizen response details[cite: 43]
	 * @param plan the plan response details[cite: 43]
	 * @return the mapped ApplicationResponse[cite: 43]
	 */
	public ApplicationResponse toResponse(
	        Application application,
	        CitizenResponse citizen,
	        PlanResponse plan) {

		return ApplicationResponse.builder()
		        .id(application.getId())
		        .applicationNumber(application.getApplicationNumber())
		        .citizenId(application.getCitizenId())
		        .planId(application.getPlanId())
		        .citizen(citizen)
		        .plan(plan)
		        .status(application.getStatus())
		        .source(application.getSource())
		        .createdAt(application.getCreatedAt())
		        .updatedAt(application.getUpdatedAt())
		        .build();
	}

}