package com.bank.bank_service.service;

import com.bank.bank_service.dto.request.CreditRequest;
import com.bank.bank_service.dto.request.DebitRequest;
import com.bank.bank_service.dto.request.TransferRequest;
import com.bank.bank_service.dto.response.TransactionResponse;

/**
 * Service interface for processing core banking transactions[cite: 40].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
public interface BankingService {

    /**
     * Debits funds from a bank account[cite: 40].
     *
     * @param request the debit transaction request details[cite: 40]
     * @return the transaction response details[cite: 40]
     */
    TransactionResponse debit(DebitRequest request);

    /**
     * Credits funds to a bank account[cite: 40].
     *
     * @param request the credit transaction request details[cite: 40]
     * @return the transaction response details[cite: 40]
     */
    TransactionResponse credit(CreditRequest request);

    /**
     * Transfers funds between bank accounts[cite: 40].
     *
     * @param request the transfer request details[cite: 40]
     * @return the transaction response details[cite: 40]
     */
    TransactionResponse transfer(TransferRequest request);
}