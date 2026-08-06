package com.ies.plan_service.service;

import java.util.List;

import com.ies.plan_service.dto.PlanRequest;
import com.ies.plan_service.dto.PlanResponse;

/**
 * Business service interface defining core operations for welfare plan management, 
 * lifecycle activation/deactivation, and retrieval routines.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface PlanService {

    /**
     * Creates a new welfare plan record.
     *
     * @param request the {@link PlanRequest} payload containing plan details
     * @return the created {@link PlanResponse} record
     */
    PlanResponse createPlan(PlanRequest request);

    /**
     * Retrieves a welfare plan by its internal database primary key ID.
     *
     * @param id the internal database ID
     * @return a {@link PlanResponse} carrying plan details
     */
    PlanResponse getPlanById(Long id);

    /**
     * Retrieves a complete list of all active or non-deleted welfare plans.
     *
     * @return a list of {@link PlanResponse} objects
     */
    List<PlanResponse> getAllPlans();

    /**
     * Retrieves a list of all currently active welfare plans.
     *
     * @return a list of active {@link PlanResponse} objects
     */
    List<PlanResponse> getActivePlans();

    /**
     * Updates an existing welfare plan record.
     *
     * @param id      the internal database ID of the plan to update
     * @param request the {@link PlanRequest} payload containing updated values
     * @return the updated {@link PlanResponse} record
     */
    PlanResponse updatePlan(Long id, PlanRequest request);

    /**
     * Activates a specific welfare plan record by ID.
     *
     * @param id the internal database ID of the plan to activate
     * @return the modified {@link PlanResponse} record
     */
    PlanResponse activatePlan(Long id);

    /**
     * Deactivates a specific welfare plan record by ID.
     *
     * @param id the internal database ID of the plan to deactivate
     * @return the modified {@link PlanResponse} record
     */
    PlanResponse deactivatePlan(Long id);

    /**
     * Soft-deletes a welfare plan record by ID.
     *
     * @param id the internal database ID of the plan to delete
     */
    void deletePlan(Long id);
}