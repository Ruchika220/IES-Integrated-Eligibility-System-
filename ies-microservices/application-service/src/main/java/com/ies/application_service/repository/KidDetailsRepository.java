package com.ies.application_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ies.application_service.entity.KidDetails;

/**
 * Repository interface for managing KidDetails entities[cite: 54].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface KidDetailsRepository extends JpaRepository<KidDetails, Long>{

    /**
     * Retrieves a list of kid details associated with an application ID[cite: 54].
     *
     * @param applicationId the application identifier[cite: 54]
     * @return a list of kid details[cite: 54]
     */
    List<KidDetails> findByApplicationId(Long applicationId);

    /**
     * Finds a specific kid record by its ID and associated application ID[cite: 54].
     *
     * @param id the kid record identifier[cite: 54]
     * @param applicationId the application identifier[cite: 54]
     * @return an optional containing the kid details[cite: 54]
     */
    Optional<KidDetails> findByIdAndApplicationId(
            Long id,
            Long applicationId);

    /**
     * Deletes kid details associated with a specific application ID[cite: 54].
     *
     * @param applicationId the application identifier[cite: 54]
     */
    void deleteByApplicationId(Long applicationId);
}