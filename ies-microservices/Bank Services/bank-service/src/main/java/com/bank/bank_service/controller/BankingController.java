package com.bank.bank_service.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bank.bank_service.dto.request.CreditRequest;
import com.bank.bank_service.dto.request.DebitRequest;
import com.bank.bank_service.dto.request.TransferRequest;
import com.bank.bank_service.dto.response.TransactionResponse;
import com.bank.bank_service.service.BankingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST controller for handling core banking transactions.
 * Manages operations like debiting, crediting, and transferring funds.
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
@RestController
@RequestMapping("/bank")
@RequiredArgsConstructor
public class BankingController {

    private final BankingService bankingService;

    /**
     * Debits an amount from a bank account.
     *
     * @param request the debit request payload
     * @return the transaction response details
     */
    @PostMapping("/debit")
    public TransactionResponse debit(
            @Valid @RequestBody DebitRequest request) {

        return bankingService.debit(request);
    }

    /**
     * Credits an amount to a bank account.
     *
     * @param request the credit request payload
     * @return the transaction response details
     */
    @PostMapping("/credit")
    public TransactionResponse credit(
            @Valid @RequestBody CreditRequest request) {

        return bankingService.credit(request);
    }

    /**
     * Transfers funds between bank accounts.
     *
     * @param request the transfer request payload
     * @return the transaction response details
     */
    @PostMapping("/transfer")
    public TransactionResponse transfer(
            @Valid @RequestBody TransferRequest request) {

        return bankingService.transfer(request);
    }
}