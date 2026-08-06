package com.ies.eligibility_service.dto.feign;

import java.time.LocalDateTime;
import java.util.UUID;

import com.ies.eligibility_service.enums.ApplicationStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object representing an application response payload 
 * retrieved from downstream microservices via OpenFeign.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationResponse {

    /**
     * The unique database primary key ID of the application.
     */
    private Long id;

    /**
     * The unique application tracking number string.
     */
    private String applicationNumber;

    /**
     * The internal database ID of the citizen who submitted the application.
     */
    private Long citizenId;

    /**
     * The internal database ID of the welfare plan associated with the application.
     */
    private Long planId;

    /**
     * The current lifecycle status of the application (e.g., PENDING, APPROVED, REJECTED).
     */
    private ApplicationStatus status;

    /**
     * The source origin channel of the application submission.
     */
    private String source;

    /**
     * The user UUID who created or processed the application record.
     */
    private UUID createdBy;

    /**
     * Timestamp recording when the application was officially submitted.
     */
    private LocalDateTime submittedAt;

    /**
     * Administrative remarks or notes associated with the application.
     */
    private String remarks;

    /**
     * Timestamp recording when the application record was initially created.
     */
    private LocalDateTime createdAt;

    /**
     * Timestamp recording when the application record was last updated.
     */
    private LocalDateTime updatedAt;

    /**
     * Comprehensive citizen profile details linked to the application.
     */
    private CitizenResponse citizen;

    /**
     * Comprehensive welfare plan configuration details linked to the application.
     */
    private PlanResponse plan;
}