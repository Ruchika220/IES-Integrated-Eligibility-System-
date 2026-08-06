package com.bank.bank_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bank.bank_service.entity.BankTransaction;

/**
 * Repository interface for data access operations related to BankTransaction entities[cite: 36].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
public interface BankTransactionRepository
        extends JpaRepository<BankTransaction, Long> {

    /**
     * Retrieves a bank transaction by its unique reference[cite: 36].
     *
     * @param transactionReference the transaction reference[cite: 36]
     * @return an Optional containing the transaction if found[cite: 36]
     */
    Optional<BankTransaction> findByTransactionReference(
            String transactionReference);

    /**
     * Retrieves a list of transactions where funds were debited from the specified account[cite: 36].
     *
     * @param account the source account number[cite: 36]
     * @return a list of matching bank transactions[cite: 36]
     */
    List<BankTransaction> findByFromAccount(String account);

    /**
     * Retrieves a list of transactions where funds were credited to the specified account[cite: 36].
     *
     * @param account the target account number[cite: 36]
     * @return a list of matching bank transactions[cite: 36]
     */
    List<BankTransaction> findByToAccount(String account);

    /**
     * Retrieves a list of transactions involving the account either as sender or receiver[cite: 36].
     *
     * @param from the source account number[cite: 36]
     * @param to   the target account number[cite: 36]
     * @return a list of matching bank transactions[cite: 36]
     */
    List<BankTransaction> findByFromAccountOrToAccount(
            String from,
            String to);
}