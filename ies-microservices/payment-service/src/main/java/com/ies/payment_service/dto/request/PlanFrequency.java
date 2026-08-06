package com.ies.payment_service.dto.request;

/**
 * Defines the frequency at which a plan benefit is provided to an eligible citizen.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public enum PlanFrequency {

    /**
     * Represents a benefit that is provided on a monthly basis.
     */
    MONTHLY,

    /**
     * Represents a benefit that is provided only once.
     */
    ONCE
}