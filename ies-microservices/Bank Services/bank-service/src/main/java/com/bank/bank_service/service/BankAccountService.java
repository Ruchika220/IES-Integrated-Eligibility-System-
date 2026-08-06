package com.bank.bank_service.service;

import java.util.List;

import com.bank.bank_service.dto.request.CreateAccountRequest;
import com.bank.bank_service.dto.request.UpdateAccountRequest;
import com.bank.bank_service.dto.response.AccountResponse;

/**
 * Service interface for managing bank account business logic[cite: 39].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
public interface BankAccountService {

    /**
     * Creates a new bank account[cite: 39].
     *
     * @param request the account creation details[cite: 39]
     * @return the created account response details[cite: 39]
     */
    AccountResponse create(CreateAccountRequest request);

    /**
     * Retrieves a list of all bank accounts[cite: 39].
     *
     * @return a list of account responses[cite: 39]
     */
    List<AccountResponse> getAll();

    /**
     * Retrieves account details by account number[cite: 39].
     *
     * @param accountNumber the unique account number[cite: 39]
     * @return the account response details[cite: 39]
     */
    AccountResponse getByAccountNumber(String accountNumber);

    /**
     * Updates an existing bank account[cite: 39].
     *
     * @param accountNumber the account number to update[cite: 39]
     * @param request       the account update details[cite: 39]
     * @return the updated account response details[cite: 39]
     */
    AccountResponse update(String accountNumber,
                           UpdateAccountRequest request);

    /**
     * Deletes a bank account by account number[cite: 39].
     *
     * @param accountNumber the account number to delete[cite: 39]
     */
    void delete(String accountNumber);
}