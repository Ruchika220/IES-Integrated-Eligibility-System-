package com.bank.bank_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bank.bank_service.entity.BankAccount;

/**
 * Repository interface for data access operations related to BankAccount entities[cite: 35].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
public interface BankAccountRepository
        extends JpaRepository<BankAccount, Long> {

    /**
     * Retrieves a bank account by its account number[cite: 35].
     *
     * @param accountNumber the account number to search for[cite: 35]
     * @return an Optional containing the bank account if found[cite: 35]
     */
    Optional<BankAccount> findByAccountNumber(String accountNumber);

    /**
     * Checks if a bank account exists with the given account number[cite: 35].
     *
     * @param accountNumber the account number to check[cite: 35]
     * @return true if the account exists, false otherwise[cite: 35]
     */
    boolean existsByAccountNumber(String accountNumber);
}