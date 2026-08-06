package com.ies.plan_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ies.plan_service.dto.PlanRequest;
import com.ies.plan_service.dto.PlanResponse;
import com.ies.plan_service.service.PlanService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST Controller exposing endpoints for welfare plan creation, retrieval, 
 * updating, and lifecycle activation/deactivation management.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@RestController
@RequestMapping("/plans")
@RequiredArgsConstructor
public class PlanController {

    /**
     * Business service layer component handling plan operations.
     */
    private final PlanService planService;

    /**
     * Retrieves a complete list of all welfare plans configured in the system.
     *
     * @return a {@link ResponseEntity} wrapping a list of {@link PlanResponse} objects
     */
    @GetMapping
    public ResponseEntity<List<PlanResponse>> getAllPlans() {
        return ResponseEntity.ok(planService.getAllPlans());
    }

    /**
     * Retrieves a list of all currently active welfare plans.
     *
     * @return a {@link ResponseEntity} wrapping a list of active {@link PlanResponse} objects
     */
    @GetMapping("/active")
    public ResponseEntity<List<PlanResponse>> getActivePlans() {
        return ResponseEntity.ok(planService.getActivePlans());
    }

    /**
     * Retrieves a specific welfare plan by its database primary key identifier.
     *
     * @param id the unique database ID of the plan
     * @return a {@link ResponseEntity} wrapping the matching {@link PlanResponse}
     */
    @GetMapping("/{id}")
    public ResponseEntity<PlanResponse> getPlanById(@PathVariable Long id) {
        return ResponseEntity.ok(planService.getPlanById(id));
    }

    /**
     * Retrieves a specific welfare plan internally by its ID.
     *
     * @param id the unique database ID of the plan
     * @return a {@link ResponseEntity} wrapping the matching {@link PlanResponse}
     */
    @GetMapping("/internal/{id}")
    public ResponseEntity<PlanResponse> getInternalPlan(@PathVariable Long id) {
        return ResponseEntity.ok(planService.getPlanById(id));
    }

    /**
     * Creates a new welfare plan record. Restricted to administrative users.
     *
     * @param request the validated {@link PlanRequest} payload containing plan details
     * @return a {@link ResponseEntity} wrapping the created {@link PlanResponse} with an HTTP 201 Created status
     */
    @PostMapping
    public ResponseEntity<PlanResponse> createPlan(@Valid @RequestBody PlanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(planService.createPlan(request));
    }

    /**
     * Updates an existing welfare plan record. Restricted to administrative users.
     *
     * @param id      the unique database ID of the plan to update
     * @param request the validated {@link PlanRequest} payload containing updated values
     * @return a {@link ResponseEntity} wrapping the updated {@link PlanResponse}
     */
    @PutMapping("/{id}")
    public ResponseEntity<PlanResponse> updatePlan(
            @PathVariable Long id,
            @Valid @RequestBody PlanRequest request) {
        return ResponseEntity.ok(planService.updatePlan(id, request));
    }

    /**
     * Activates a specific welfare plan by ID. Restricted to administrative users.
     *
     * @param id the unique database ID of the plan to activate
     * @return a {@link ResponseEntity} wrapping the modified {@link PlanResponse}
     */
    @PatchMapping("/{id}/activate")
    public ResponseEntity<PlanResponse> activatePlan(@PathVariable Long id) {
        return ResponseEntity.ok(planService.activatePlan(id));
    }

    /**
     * Deactivates a specific welfare plan by ID. Restricted to administrative users.
     *
     * @param id the unique database ID of the plan to deactivate
     * @return a {@link ResponseEntity} wrapping the modified {@link PlanResponse}
     */
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<PlanResponse> deactivatePlan(@PathVariable Long id) {
        return ResponseEntity.ok(planService.deactivatePlan(id));
    }

    /**
     * Deletes a specific welfare plan record by ID. Restricted to administrative users.
     *
     * @param id the unique database ID of the plan to delete
     * @return a {@link ResponseEntity} with an HTTP 204 No Content status
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlan(@PathVariable Long id) {
        planService.deletePlan(id);
        return ResponseEntity.noContent().build();
    }
}