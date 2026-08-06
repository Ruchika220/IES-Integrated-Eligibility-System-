package com.ies.plan_service.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ies.plan_service.dto.PlanRequest;
import com.ies.plan_service.dto.PlanResponse;
import com.ies.plan_service.entity.Plan;
import com.ies.plan_service.exception.BadRequestException;
import com.ies.plan_service.exception.DuplicateResourceException;
import com.ies.plan_service.exception.ResourceNotFoundException;
import com.ies.plan_service.mapper.PlanMapper;
import com.ies.plan_service.repository.PlanRepository;
import com.ies.plan_service.service.PlanService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Enterprise service implementation of {@link PlanService} handling business logic 
 * for welfare plan creation, validation, updates, activation lifecycles, and soft deletions.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PlanServiceImpl implements PlanService {

    private final PlanRepository planRepository;
    private final PlanMapper planMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    public PlanResponse createPlan(PlanRequest request) {
        log.info("Request received to create plan with name: {}", request.getPlanName());

        if (planRepository.existsByPlanName(request.getPlanName())) {
            log.warn("Failed to create plan. Plan already exists with name: {}", request.getPlanName());
            throw new DuplicateResourceException("Plan already exists.");
        }

        validatePlan(request);

        Plan plan = planMapper.toEntity(request);
        Plan savedPlan = planRepository.save(plan);

        log.info("Successfully created plan with ID: {}", savedPlan.getId());
        return planMapper.toResponse(savedPlan);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PlanResponse getPlanById(Long id) {
        log.info("Fetching plan by ID: {}", id);

        Plan plan = planRepository.findById(id)
                .filter(p -> !Boolean.TRUE.equals(p.getDeleted()))
                .orElseThrow(() -> {
                    log.warn("Plan not found with ID: {}", id);
                    return new ResourceNotFoundException("Plan not found.");
                });

        return planMapper.toResponse(plan);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<PlanResponse> getAllPlans() {
        log.info("Fetching all active/non-deleted plans");

        List<PlanResponse> plans = planRepository.findByDeletedFalse()
                .stream()
                .map(planMapper::toResponse)
                .toList();

        log.info("Retrieved {} plans", plans.size());
        return plans;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<PlanResponse> getActivePlans() {
        log.info("Fetching all active plans");

        List<PlanResponse> plans = planRepository.findByActiveTrueAndDeletedFalse()
                .stream()
                .map(planMapper::toResponse)
                .toList();

        log.info("Retrieved {} active plans", plans.size());
        return plans;
    }

    /**
     * Validates business constraint rules for welfare plans, such as age ranges and child thresholds.
     *
     * @param request the {@link PlanRequest} to evaluate
     * @throws BadRequestException if validation checks fail
     */
    private void validatePlan(PlanRequest request) {
        log.debug("Validating plan request parameters");

        if (request.getMinAge() != null
                && request.getMaxAge() != null
                && request.getMinAge() > request.getMaxAge()) {
            log.error("Validation failed: Minimum age ({}) cannot be greater than maximum age ({})", 
                    request.getMinAge(), request.getMaxAge());
            throw new BadRequestException("Minimum age cannot be greater than maximum age.");
        }

        if (request.getMaxChildren() != null
                && request.getMaxChildren() < 0) {
            log.error("Validation failed: Maximum children ({}) cannot be negative", request.getMaxChildren());
            throw new BadRequestException("Maximum children cannot be negative.");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PlanResponse updatePlan(Long id, PlanRequest request) {
        log.info("Request received to update plan with ID: {}", id);

        Plan plan = planRepository.findById(id)
                .filter(p -> !Boolean.TRUE.equals(p.getDeleted()))
                .orElseThrow(() -> {
                    log.warn("Failed to update. Plan not found with ID: {}", id);
                    return new ResourceNotFoundException("Plan not found.");
                });

        if (!plan.getPlanName().equalsIgnoreCase(request.getPlanName())
                && planRepository.existsByPlanName(request.getPlanName())) {
            log.warn("Failed to update plan. Plan name already exists: {}", request.getPlanName());
            throw new DuplicateResourceException("Plan name already exists.");
        }

        validatePlan(request);

        plan.setPlanName(request.getPlanName());
        plan.setPlanCategory(request.getPlanCategory());
        plan.setDescription(request.getDescription());
        plan.setBenefitAmount(request.getBenefitAmount());
        plan.setFrequency(request.getFrequency());
        plan.setMinAge(request.getMinAge());
        plan.setMaxAge(request.getMaxAge());
        plan.setIncomeLimit(request.getIncomeLimit());
        plan.setEmploymentRequired(request.getEmploymentRequired());
        plan.setMaxChildren(request.getMaxChildren());

        if (request.getActive() != null) {
            plan.setActive(request.getActive());
        }

        Plan updatedPlan = planRepository.save(plan);
        log.info("Successfully updated plan with ID: {}", updatedPlan.getId());

        return planMapper.toResponse(updatedPlan);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PlanResponse activatePlan(Long id) {
        log.info("Request received to activate plan with ID: {}", id);

        Plan plan = planRepository.findById(id)
                .filter(p -> !Boolean.TRUE.equals(p.getDeleted()))
                .orElseThrow(() -> {
                    log.warn("Failed to activate. Plan not found with ID: {}", id);
                    return new ResourceNotFoundException("Plan not found.");
                });

        plan.setActive(true);
        Plan savedPlan = planRepository.save(plan);

        log.info("Successfully activated plan with ID: {}", id);
        return planMapper.toResponse(savedPlan);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PlanResponse deactivatePlan(Long id) {
        log.info("Request received to deactivate plan with ID: {}", id);

        Plan plan = planRepository.findById(id)
                .filter(p -> !Boolean.TRUE.equals(p.getDeleted()))
                .orElseThrow(() -> {
                    log.warn("Failed to deactivate. Plan not found with ID: {}", id);
                    return new ResourceNotFoundException("Plan not found.");
                });

        plan.setActive(false);
        Plan savedPlan = planRepository.save(plan);

        log.info("Successfully deactivated plan with ID: {}", id);
        return planMapper.toResponse(savedPlan);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deletePlan(Long id) {
        log.info("Request received to soft-delete plan with ID: {}", id);

        Plan plan = planRepository.findById(id)
                .filter(p -> !Boolean.TRUE.equals(p.getDeleted()))
                .orElseThrow(() -> {
                    log.warn("Failed to delete. Plan not found with ID: {}", id);
                    return new ResourceNotFoundException("Plan not found.");
                });

        plan.setDeleted(true);
        planRepository.save(plan);

        log.info("Successfully soft-deleted plan with ID: {}", id);
    }
}