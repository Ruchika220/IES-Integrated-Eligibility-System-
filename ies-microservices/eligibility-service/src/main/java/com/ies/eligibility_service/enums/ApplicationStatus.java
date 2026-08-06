package com.ies.eligibility_service.enums;

/**
 * Enumeration representing the various lifecycle statuses of an application.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public enum ApplicationStatus {

    /** Application is saved as a draft. */
    DRAFT,

    /** Application has been submitted by the user. */
    SUBMITTED,

    /** Application is currently under review by case workers. */
    UNDER_REVIEW,

    /** Application is undergoing eligibility assessment checks. */
    ELIGIBILITY_CHECK,

    /** Application has been approved. */
    APPROVED,

    /** Application has been rejected. */
    REJECTED,

    /** Application is undergoing payment processing. */
    PAYMENT_PROCESSING,
    
    /** Application is payment processed. */
    PAYMENT_DONE,

    /** Benefit has been successfully issued. */
    BENEFIT_ISSUED
}