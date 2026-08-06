package com.ies.benefit_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ies.benefit_service.entity.BenefitTransaction;

/**
 * Spring Data JPA repository for managing {@link BenefitTransaction} entities[cite: 11].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface BenefitRepository
        extends JpaRepository<BenefitTransaction, Long> {

    /**
     * Checks whether a benefit transaction exists for the given application ID[cite: 11].
     *
     * @param applicationId the unique application ID[cite: 11]
     * @return true if a transaction exists, false otherwise[cite: 11]
     */
    boolean existsByApplicationId(Long applicationId);
    
    /**
     * Checks whether a benefit transaction exists for the given application number[cite: 11].
     *
     * @param applicationNumber the unique application number string[cite: 11]
     * @return true if a transaction exists, false otherwise[cite: 11]
     */
    boolean existsByApplicationNumber(String applicationNumber);

    /**
     * Finds a benefit transaction by its application ID[cite: 11].
     *
     * @param applicationId the unique application ID[cite: 11]
     * @return an {@link Optional} containing the benefit transaction if found[cite: 11]
     */
    Optional<BenefitTransaction> findByApplicationId(Long applicationId);
    
    Optional<BenefitTransaction> findByApplicationNumber(String applicationNumber);

}