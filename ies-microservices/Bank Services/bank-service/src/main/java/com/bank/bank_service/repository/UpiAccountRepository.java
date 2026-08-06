package com.bank.bank_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bank.bank_service.entity.UpiAccount;

/**
 * Repository interface for data access operations related to UpiAccount entities[cite: 37].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
public interface UpiAccountRepository
        extends JpaRepository<UpiAccount, Long> {

    /**
     * Retrieves a UPI account by its UPI ID[cite: 37].
     *
     * @param upiId the UPI identifier[cite: 37]
     * @return an Optional containing the UPI account if found[cite: 37]
     */
    Optional<UpiAccount> findByUpiId(String upiId);

    /**
     * Checks if a UPI account exists with the given UPI ID[cite: 37].
     *
     * @param upiId the UPI identifier to check[cite: 37]
     * @return true if the UPI ID exists, false otherwise[cite: 37]
     */
    boolean existsByUpiId(String upiId);
}