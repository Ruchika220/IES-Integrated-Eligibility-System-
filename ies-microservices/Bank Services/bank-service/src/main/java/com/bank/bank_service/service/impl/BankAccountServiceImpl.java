package com.bank.bank_service.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.bank.bank_service.dto.request.CreateAccountRequest;
import com.bank.bank_service.dto.request.UpdateAccountRequest;
import com.bank.bank_service.dto.response.AccountResponse;
import com.bank.bank_service.entity.BankAccount;
import com.bank.bank_service.enums.AccountStatus;
import com.bank.bank_service.repository.BankAccountRepository;
import com.bank.bank_service.service.BankAccountService;
import com.bank.bank_service.util.AccountNumberGenerator;

import lombok.RequiredArgsConstructor;

/**
 * Service implementation for managing bank account business logic[cite: 45].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
@Service
@RequiredArgsConstructor
public class BankAccountServiceImpl implements BankAccountService {

    private final BankAccountRepository repository;

    /**
     * Creates a new bank account[cite: 45].
     *
     * @param request the account creation details[cite: 45]
     * @return the created account response details[cite: 45]
     */
    @Override
    public AccountResponse create(CreateAccountRequest request) {

        String accountNumber;

        do {
            accountNumber = AccountNumberGenerator.generate();
        } while (repository.existsByAccountNumber(accountNumber));

        BankAccount account = BankAccount.builder()
                .accountNumber(accountNumber)
                .accountHolderName(request.getAccountHolderName())
                .bankName(request.getBankName())
                .ifscCode(request.getIfscCode())
                .accountType(request.getAccountType())
                .balance(request.getOpeningBalance())
                .status(AccountStatus.ACTIVE)
                .build();

        repository.save(account);

        return map(account);
    }

    /**
     * Retrieves a list of all bank accounts[cite: 45].
     *
     * @return a list of account responses[cite: 45]
     */
    @Override
    public List<AccountResponse> getAll() {
        return repository.findAll()
                .stream()
                .map(this::map)
                .toList();
    }

    /**
     * Retrieves account details by account number[cite: 45].
     *
     * @param accountNumber the unique account number[cite: 45]
     * @return the account response details[cite: 45]
     */
    @Override
    public AccountResponse getByAccountNumber(String accountNumber) {

        return repository.findByAccountNumber(accountNumber)
                .map(this::map)
                .orElseThrow(() ->
                        new RuntimeException("Account not found"));
    }

    /**
     * Updates an existing bank account[cite: 45].
     *
     * @param accountNumber the account number to update[cite: 45]
     * @param request       the account update details[cite: 45]
     * @return the updated account response details[cite: 45]
     */
    @Override
    public AccountResponse update(String accountNumber,
                                  UpdateAccountRequest request) {

        BankAccount account =
                repository.findByAccountNumber(accountNumber)
                        .orElseThrow(() ->
                                new RuntimeException("Account not found"));

        account.setAccountHolderName(request.getAccountHolderName());
        account.setIfscCode(request.getIfscCode());

        if (request.getStatus() != null)
            account.setStatus(request.getStatus());

        repository.save(account);

        return map(account);
    }

    /**
     * Deletes (closes) a bank account by account number[cite: 45].
     *
     * @param accountNumber the account number to delete[cite: 45]
     */
    @Override
    public void delete(String accountNumber) {

        BankAccount account =
                repository.findByAccountNumber(accountNumber)
                        .orElseThrow(() ->
                                new RuntimeException("Account not found"));

        account.setStatus(AccountStatus.CLOSED);

        repository.save(account);
    }

    /**
     * Maps a BankAccount entity to an AccountResponse DTO[cite: 45].
     *
     * @param account the BankAccount entity[cite: 45]
     * @return the AccountResponse DTO[cite: 45]
     */
    private AccountResponse map(BankAccount account) {

        return AccountResponse.builder()
                .accountNumber(account.getAccountNumber())
                .accountHolderName(account.getAccountHolderName())
                .bankName(account.getBankName())
                .ifscCode(account.getIfscCode())
                .accountType(account.getAccountType())
                .balance(account.getBalance())
                .status(account.getStatus())
                .build();
    }
}