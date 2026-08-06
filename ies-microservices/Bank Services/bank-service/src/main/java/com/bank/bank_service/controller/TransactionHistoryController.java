package com.bank.bank_service.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bank.bank_service.dto.response.TransactionResponse;
import com.bank.bank_service.dto.response.UpiPaymentResponse;
import com.bank.bank_service.service.TransactionHistoryService;

import lombok.RequiredArgsConstructor;

/**
 * REST controller for fetching transaction histories and account statements.
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionHistoryController {

    private final TransactionHistoryService service;

    /**
     * Retrieves a specific bank transaction by its reference ID.
     *
     * @param reference the unique transaction reference
     * @return the transaction response details
     */
    @GetMapping("/reference/{reference}")
    public TransactionResponse getTransaction(
            @PathVariable String reference) {

        return service.getBankTransaction(reference);
    }

    /**
     * Retrieves the complete transaction history for a specific account.
     *
     * @param accountNumber the account number
     * @return a list of transaction responses
     */
    @GetMapping("/account/{accountNumber}")
    public List<TransactionResponse> getAccountHistory(
            @PathVariable String accountNumber) {

        return service.getAccountTransactions(accountNumber);
    }

    /**
     * Retrieves the UPI transaction history associated with a UPI ID.
     *
     * @param upiId the UPI identifier
     * @return a list of UPI payment responses
     */
    @GetMapping("/upi/{upiId}")
    public List<UpiPaymentResponse> getUpiHistory(
            @PathVariable String upiId) {

        return service.getUpiTransactions(upiId);
    }

    /**
     * Generates a mini-statement containing recent transactions for an account.
     *
     * @param accountNumber the account number
     * @return a list of recent transaction responses
     */
    @GetMapping("/account/{accountNumber}/mini-statement")
    public List<TransactionResponse> miniStatement(
            @PathVariable String accountNumber) {

        return service.getMiniStatement(accountNumber);
    }
}