package com.ies.report_service.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request DTO used to filter and generate application reports.
 * <p>
 * Supports filtering based on citizen details, applicant type, application
 * status, plan, application creation date, and report scope.
 * </p>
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
public class ReportFilterRequest {

    /**
     * Search term used to filter applications by citizen ID, citizen name,
     * or citizen number.
     * <p>
     * A {@code null} or blank value indicates that applications for all
     * citizens should be included.
     * </p>
     */
    private String citizenSearch;

    /**
     * Filters applications based on who submitted the application.
     * <p>
     * Supported values are:
     * <ul>
     *     <li>{@code ALL} - Includes applications submitted by both citizens and workers.</li>
     *     <li>{@code CITIZEN} - Includes applications submitted by citizens.</li>
     *     <li>{@code WORKER} - Includes applications submitted by workers.</li>
     * </ul>
     * Defaults to {@code ALL}.
     */
    @Builder.Default
    private String appliedBy = "ALL";

    /**
     * Filters applications based on their grouped status.
     * <p>
     * Supported values are:
     * <ul>
     *     <li>{@code ALL} - Includes applications with any status.</li>
     *     <li>{@code APPROVED} - Includes approved applications.</li>
     *     <li>{@code REJECTED} - Includes rejected applications.</li>
     *     <li>{@code PENDING} - Includes applications that are still pending.</li>
     * </ul>
     * Defaults to {@code ALL}.
     */
    @Builder.Default
    private String statusGroup = "ALL";

    /**
     * Filters applications by plan ID.
     * <p>
     * A {@code null} value indicates that applications from all plans
     * should be included.
     */
    private Long planId;

    /**
     * Specifies the start date of the application creation date range.
     * If {@code null}, no lower date boundary is applied.
     */
    private LocalDate fromDate;

    /**
     * Specifies the end date of the application creation date range.
     * If {@code null}, no upper date boundary is applied.
     */
    private LocalDate toDate;

    /**
     * Defines the scope and level of detail included in the generated report.
     * <p>
     * Supported values are:
     * <ul>
     *     <li>{@code SUMMARY} - Provides a summary of applications.</li>
     *     <li>{@code PAYMENT} - Includes payment-related information.</li>
     *     <li>{@code ELIGIBILITY} - Includes eligibility-related information.</li>
     *     <li>{@code BENEFIT} - Includes benefit-related information.</li>
     *     <li>{@code FULL} - Includes all available report information.</li>
     * </ul>
     * Defaults to {@code SUMMARY}.
     */
    @Builder.Default
    private String scope = "SUMMARY";
}