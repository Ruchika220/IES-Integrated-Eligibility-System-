package com.ies.report_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response DTO representing a single row in the generated application report.
 * <p>
 * Contains core application information and optional eligibility, payment,
 * and benefit details. The optional sections are populated based on the
 * requested report scope.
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
public class ReportRowResponse {

    // -------------------------------------------------------------------------
    // Core Application Information
    // -------------------------------------------------------------------------

    /**
     * Unique identifier of the application.
     */
    private Long id;

    /**
     * Unique application number assigned to the application.
     */
    private String applicationNumber;

    /**
     * Name of the citizen associated with the application.
     */
    private String citizenName;

    /**
     * Unique citizen number of the applicant.
     */
    private String citizenNumber;

    /**
     * Name of the plan for which the application was submitted.
     */
    private String planName;

    /**
     * Source indicating who submitted the application,
     * such as a citizen or a worker.
     */
    private String source;

    /**
     * Current status of the application.
     */
    private String status;

    /**
     * Date and time when the application was initially created.
     */
    private LocalDateTime appliedOn;

    /**
     * Date and time when the application was submitted.
     */
    private LocalDateTime submittedAt;

    // -------------------------------------------------------------------------
    // Eligibility Information
    // -------------------------------------------------------------------------

    /**
     * Current eligibility status of the application.
     * <p>
     * Populated only when the requested report scope includes eligibility
     * information.
     * </p>
     */
    private String eligibilityStatus;

    /**
     * Benefit amount determined during the eligibility assessment.
     * <p>
     * Populated only when the requested report scope includes eligibility
     * information.
     * </p>
     */
    private BigDecimal eligibilityBenefitAmount;

    /**
     * Reason provided when the application is denied during eligibility
     * assessment.
     * <p>
     * Populated only when the requested report scope includes eligibility
     * information.
     * </p>
     */
    private String eligibilityDenialReason;

    // -------------------------------------------------------------------------
    // Payment Information
    // -------------------------------------------------------------------------

    /**
     * Current payment status associated with the application.
     * <p>
     * Populated only when the requested report scope includes payment
     * information.
     * </p>
     */
    private String paymentStatus;

    /**
     * Payment method used for the application.
     * <p>
     * Populated only when the requested report scope includes payment
     * information.
     * </p>
     */
    private String paymentMethod;

    /**
     * Reference number associated with the payment.
     * <p>
     * Populated only when the requested report scope includes payment
     * information.
     * </p>
     */
    private String paymentReference;

    /**
     * Bank transaction reference associated with the payment.
     * <p>
     * Populated only when the requested report scope includes payment
     * information.
     * </p>
     */
    private String bankTransactionReference;

    /**
     * Processing fee charged for the application.
     * <p>
     * Populated only when the requested report scope includes payment
     * information.
     * </p>
     */
    private BigDecimal processingFee;

    /**
     * Date and time when the payment was completed.
     * <p>
     * Populated only when the requested report scope includes payment
     * information.
     * </p>
     */
    private LocalDateTime paidAt;

    // -------------------------------------------------------------------------
    // Benefit Information
    // -------------------------------------------------------------------------

    /**
     * Current status of the benefit associated with the application.
     * <p>
     * Populated only when the requested report scope includes benefit
     * information.
     * </p>
     */
    private String benefitStatus;

    /**
     * Amount of the benefit granted to the eligible citizen.
     * <p>
     * Populated only when the requested report scope includes benefit
     * information.
     * </p>
     */
    private BigDecimal benefitAmount;

    /**
     * Transaction reference associated with the benefit disbursement.
     * <p>
     * Populated only when the requested report scope includes benefit
     * information.
     * </p>
     */
    private String benefitTransactionReference;

    /**
     * Date and time when the benefit was sent to the citizen.
     * <p>
     * Populated only when the requested report scope includes benefit
     * information.
     * </p>
     */
    private LocalDateTime benefitSentAt;
}