package com.bank.bank_service.service;

import java.util.List;

import com.bank.bank_service.dto.response.TransactionResponse;
import com.bank.bank_service.dto.response.UpiPaymentResponse;

/**
 * Service interface for querying transaction histories and statements[cite: 41].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
public interface TransactionHistoryService {

    /**
     * Retrieves a specific bank transaction by its reference ID[cite: 41].
     *
     * @param reference the transaction reference[cite: 41]
     * @return the transaction response details[cite: 41]
     */
    TransactionResponse getBankTransaction(
            String reference);

    /**
     * Retrieves all transactions associated with a specific account[cite: 41].
     *
     * @param accountNumber the account number[cite: 41]
     * @return a list of transaction responses[cite: 41]
     */
    List<TransactionResponse> getAccountTransactions(
            String accountNumber);

    /**
     * Retrieves UPI payment transactions for a given UPI ID[cite: 41].
     *
     * @param upiId the UPI identifier[cite: 41]
     * @return a list of UPI payment responses[cite: 41]
     */
    List<UpiPaymentResponse> getUpiTransactions(
            String upiId);

    /**
     * Generates a mini-statement of recent transactions for an account[cite: 41].
     *
     * @param accountNumber the account number[cite: 41]
     * @return a list of recent transaction responses[cite: 41]
     */
    List<TransactionResponse> getMiniStatement(
            String accountNumber);
}