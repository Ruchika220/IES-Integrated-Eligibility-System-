package com.ies.application_service.enums;

/**
 * Enumeration representing the status lifecycle of a payment.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public enum PaymentStatus {

    /** Payment has been initialized and is pending completion. */
    PENDING,

    /** Payment is currently being processed. */
    PROCESSING,

    /** Payment was successfully completed. */
    SUCCESS,

    /** Payment attempt failed. */
    FAILED,

    /** Payment token or session has expired. */
    EXPIRED,

    /** Payment was cancelled. */
    CANCELLED

}