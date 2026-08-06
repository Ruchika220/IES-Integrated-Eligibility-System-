package com.ies.application_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ies.application_service.entity.EducationDetails;

/**
 * Repository interface for managing EducationDetails entities[cite: 51].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface EducationDetailsRepository extends JpaRepository<EducationDetails, Long> {

    /**
     * Finds education details by associated application ID[cite: 51].
     *
     * @param applicationId the application identifier[cite: 51]
     * @return an optional containing the education details[cite: 51]
     */
    Optional<EducationDetails> findByApplicationId(Long applicationId);

    /**
     * Checks if education details exist for a given application ID[cite: 51].
     *
     * @param applicationId the application identifier[cite: 51]
     * @return true if education details exist, false otherwise[cite: 51]
     */
    boolean existsByApplicationId(Long applicationId);

    /**
     * Deletes education details associated with a specific application ID[cite: 51].
     *
     * @param applicationId the application identifier[cite: 51]
     */
    void deleteByApplicationId(Long applicationId);
}