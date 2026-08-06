package com.ies.application_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ies.application_service.entity.FamilyDetails;

/**
 * Repository interface for managing FamilyDetails entities[cite: 52].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface FamilyDetailsRepository
        extends JpaRepository<FamilyDetails, Long> {

    /**
     * Finds family details by associated application ID[cite: 52].
     *
     * @param applicationId the application identifier[cite: 52]
     * @return an optional containing the family details[cite: 52]
     */
    Optional<FamilyDetails> findByApplicationId(Long applicationId);

    /**
     * Checks if family details exist for a given application ID[cite: 52].
     *
     * @param applicationId the application identifier[cite: 52]
     * @return true if family details exist, false otherwise[cite: 52]
     */
    boolean existsByApplicationId(Long applicationId);

    /**
     * Deletes family details associated with a specific application ID[cite: 52].
     *
     * @param applicationId the application identifier[cite: 52]
     */
    void deleteByApplicationId(Long applicationId);
}