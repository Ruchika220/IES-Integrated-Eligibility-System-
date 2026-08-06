package com.ies.application_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ies.application_service.entity.IncomeDetails;

/**
 * Repository interface for managing IncomeDetails entities[cite: 53].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface IncomeDetailsRepository
        extends JpaRepository<IncomeDetails, Long> {

    /**
     * Finds income details by associated application ID[cite: 53].
     *
     * @param applicationId the application identifier[cite: 53]
     * @return an optional containing the income details[cite: 53]
     */
    Optional<IncomeDetails> findByApplicationId(Long applicationId);

    /**
     * Checks if income details exist for a given application ID[cite: 53].
     *
     * @param applicationId the application identifier[cite: 53]
     * @return true if income details exist, false otherwise[cite: 53]
     */
    boolean existsByApplicationId(Long applicationId);

    /**
     * Deletes income details associated with a specific application ID[cite: 53].
     *
     * @param applicationId the application identifier[cite: 53]
     */
    void deleteByApplicationId(Long applicationId);
}