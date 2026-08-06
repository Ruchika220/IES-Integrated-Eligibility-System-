package com.ies.eligibility_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ies.eligibility_service.entity.EligibilityResult;

/**
 * Spring Data JPA repository for performing database operations on {@link EligibilityResult} entities[cite: 29].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface EligibilityResultRepository extends JpaRepository<EligibilityResult, Long> {

    /**
     * Checks if an eligibility result record exists by application ID[cite: 29].
     *
     * @param applicationId the application ID
     * @return true if the record exists, false otherwise
     */
    boolean existsByApplicationId(Long applicationId);

    /**
     * Finds an eligibility result record by application ID[cite: 29].
     *
     * @param applicationId the application ID
     * @return an {@link Optional} containing the eligibility result if found
     */
    Optional<EligibilityResult> findByApplicationId(Long applicationId);

    /**
     * Finds an eligibility result record by application tracking number[cite: 29].
     *
     * @param applicationNumber the application tracking number string
     * @return an {@link Optional} containing the eligibility result if found
     */
    Optional<EligibilityResult> findByApplicationNumber(String applicationNumber);
}