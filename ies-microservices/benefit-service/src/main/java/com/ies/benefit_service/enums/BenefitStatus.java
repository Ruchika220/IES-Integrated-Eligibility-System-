package com.ies.benefit_service.enums;

/**
 * Enumeration representing the possible statuses of a benefit disbursement.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public enum BenefitStatus {

    /** The benefit disbursement is pending approval or initiation. */
    PENDING,

    /** The benefit disbursement is currently being processed. */
    PROCESSING,

    /** The benefit has been successfully sent/disbursed. */
    SENT,

    /** The benefit disbursement has failed. */
    FAILED

}