package com.ies.application_service.enums;

/**
 * Enumeration representing the various statuses an application can go through[cite: 33].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public enum ApplicationStatus {

    /** Application is in draft mode[cite: 33]. */
    DRAFT,

    /** Application has been submitted[cite: 33]. */
    SUBMITTED,

    /** Application is currently under review[cite: 33]. */
    UNDER_REVIEW,

    /** Application is undergoing eligibility checks[cite: 33]. */
    ELIGIBILITY_CHECK,

    /** Application has been approved[cite: 33]. */
    APPROVED,

    /** Application has been rejected[cite: 33]. */
    REJECTED,

    /** Payment is currently being processed[cite: 33]. */
    PAYMENT_PROCESSING,
    
    /** Payment has been completed[cite: 33]. */
    PAYMENT_DONE,

    /** Benefit has been issued for the application[cite: 33]. */
    BENEFIT_ISSUED

}