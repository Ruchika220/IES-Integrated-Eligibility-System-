package com.ies.application_service.dto.response;

import java.time.LocalDateTime;

import com.ies.application_service.dto.feign.CitizenResponse;
import com.ies.application_service.dto.feign.PlanResponse;
import com.ies.application_service.enums.ApplicationSource;
import com.ies.application_service.enums.ApplicationStatus;

import lombok.Builder;
import lombok.Data;

/**
 * Data Transfer Object representing an application response[cite: 19].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Data
@Builder
public class ApplicationResponse {

	/** The unique identifier of the application[cite: 19]. */
	private Long id;

	/** The unique application reference number[cite: 19]. */
	private String applicationNumber;

	/** The identifier of the citizen[cite: 19]. */
	private Long citizenId;

	/** The identifier of the plan[cite: 19]. */
	private Long planId;

	/** The detailed citizen response information[cite: 19]. */
	private CitizenResponse citizen;

	/** The detailed plan response information[cite: 19]. */
	private PlanResponse plan;

	/** The current status of the application[cite: 19]. */
	private ApplicationStatus status;

	/** The source through which the application was created[cite: 19]. */
	private ApplicationSource source;

	/** The timestamp when the application was created[cite: 19]. */
	private LocalDateTime createdAt;

	/** The timestamp when the application was last updated[cite: 19]. */
	private LocalDateTime updatedAt;
}