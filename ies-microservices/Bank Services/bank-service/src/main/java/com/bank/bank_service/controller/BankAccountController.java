package com.bank.bank_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.bank.bank_service.dto.request.CreateAccountRequest;
import com.bank.bank_service.dto.request.UpdateAccountRequest;
import com.bank.bank_service.dto.response.AccountResponse;
import com.bank.bank_service.service.BankAccountService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST controller responsible for managing bank accounts.
 * Handles operations such as creation, retrieval, updates, and deletion of accounts.
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
@Validated
public class BankAccountController {

    private final BankAccountService service;

    /**
     * Creates a new bank account.
     *
     * @param request object containing creation details
     * @return the created account details
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse create(
            @Valid @RequestBody CreateAccountRequest request) {

        return service.create(request);
    }

    /**
     * Retrieves a list of all bank accounts.
     *
     * @return a list of account responses
     */
    @GetMapping
    public List<AccountResponse> getAll() {

        return service.getAll();
    }

    /**
     * Retrieves account details by account number.
     *
     * @param accountNumber the unique account number
     * @return the account response details
     */
    @GetMapping("/{accountNumber}")
    public AccountResponse getByAccountNumber(
            @PathVariable String accountNumber) {

        return service.getByAccountNumber(accountNumber);
    }

    /**
     * Updates an existing bank account.
     *
     * @param accountNumber the unique account number to update
     * @param request       the object containing update details
     * @return the updated account response details
     */
    @PutMapping("/{accountNumber}")
    public AccountResponse update(
            @PathVariable String accountNumber,
            @Valid @RequestBody UpdateAccountRequest request) {

        return service.update(accountNumber, request);
    }

    /**
     * Deletes a bank account by account number.
     *
     * @param accountNumber the unique account number to delete
     */
    @DeleteMapping("/{accountNumber}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable String accountNumber) {

        service.delete(accountNumber);
    }
}