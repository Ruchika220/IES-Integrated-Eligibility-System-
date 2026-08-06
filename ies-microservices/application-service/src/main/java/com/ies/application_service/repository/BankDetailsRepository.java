package com.ies.application_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ies.application_service.entity.BankDetails;

/**
 * Repository interface for managing BankDetails entities[cite: 50].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface BankDetailsRepository extends JpaRepository<BankDetails, Long>{

    /**
     * Finds bank details by associated application ID[cite: 50].
     *
     * @param applicationId the application identifier[cite: 50]
     * @return an optional containing the bank details[cite: 50]
     */
    Optional<BankDetails> findByApplicationId(Long applicationId);

    /**
     * Checks if bank details exist for a given application ID[cite: 50].
     *
     * @param applicationId the application identifier[cite: 50]
     * @return true if bank details exist, false otherwise[cite: 50]
     */
    boolean existsByApplicationId(Long applicationId);

    /**
     * Deletes bank details associated with a specific application ID[cite: 50].
     *
     * @param applicationId the application identifier[cite: 50]
     */
    void deleteByApplicationId(Long applicationId);
}