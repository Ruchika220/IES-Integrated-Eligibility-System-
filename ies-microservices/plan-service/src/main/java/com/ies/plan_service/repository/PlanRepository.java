package com.ies.plan_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ies.plan_service.entity.Plan;

/**
 * Spring Data JPA repository for performing database operations on {@link Plan} entities.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface PlanRepository extends JpaRepository<Plan, Long> {

    /**
     * Finds a welfare plan record by its unique name.
     *
     * @param planName the plan name
     * @return an {@link Optional} containing the plan if found
     */
    Optional<Plan> findByPlanName(String planName);

    /**
     * Checks if a plan record exists with the specified plan name.
     *
     * @param planName the plan name to check
     * @return true if the plan exists, false otherwise
     */
    boolean existsByPlanName(String planName);

    /**
     * Retrieves a list of all plans that are currently active and not soft-deleted.
     *
     * @return a list of active {@link Plan} entities
     */
    List<Plan> findByActiveTrueAndDeletedFalse();

    /**
     * Retrieves a list of all plans that have not been soft-deleted.
     *
     * @return a list of active/inactive {@link Plan} entities excluding deleted records
     */
    List<Plan> findByDeletedFalse();
}