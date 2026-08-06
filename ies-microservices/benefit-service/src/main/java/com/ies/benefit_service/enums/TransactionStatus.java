package com.ies.benefit_service.enums;

/**
 * Enumeration representing the status of an external transaction.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public enum TransactionStatus {
    /** Transaction is pending. */
    PENDING,
    /** Transaction completed successfully. */
    SUCCESS,
    /** Transaction failed. */
    FAILED
}