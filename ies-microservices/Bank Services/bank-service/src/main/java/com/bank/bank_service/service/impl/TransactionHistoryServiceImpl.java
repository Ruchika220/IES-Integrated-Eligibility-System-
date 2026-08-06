package com.bank.bank_service.service.impl;

import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.bank_service.dto.response.TransactionResponse;
import com.bank.bank_service.dto.response.UpiPaymentResponse;
import com.bank.bank_service.entity.BankTransaction;
import com.bank.bank_service.entity.UpiTransaction;
import com.bank.bank_service.repository.BankTransactionRepository;
import com.bank.bank_service.repository.UpiTransactionRepository;
import com.bank.bank_service.service.TransactionHistoryService;

import lombok.RequiredArgsConstructor;

/**
 * Service implementation for querying transaction histories and statements[cite: 47].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TransactionHistoryServiceImpl
        implements TransactionHistoryService {

    private final BankTransactionRepository bankRepository;

    private final UpiTransactionRepository upiRepository;

    /**
     * Retrieves a specific bank transaction by its reference ID[cite: 47].
     *
     * @param reference the transaction reference[cite: 47]
     * @return the transaction response details[cite: 47]
     */
    @Override
    public TransactionResponse getBankTransaction(
            String reference) {

        BankTransaction txn =
                bankRepository.findByTransactionReference(reference)
                        .orElseThrow(() ->
                                new RuntimeException("Transaction not found"));

        return map(txn);
    }

    /**
     * Retrieves all transactions associated with a specific account[cite: 47].
     *
     * @param accountNumber the account number[cite: 47]
     * @return a list of transaction responses[cite: 47]
     */
    @Override
    public List<TransactionResponse> getAccountTransactions(
            String accountNumber) {

        return bankRepository
                .findByFromAccountOrToAccount(
                        accountNumber,
                        accountNumber)
                .stream()
                .map(this::map)
                .toList();
    }

    /**
     * Retrieves UPI payment transactions for a given UPI ID[cite: 47].
     *
     * @param upiId the UPI identifier[cite: 47]
     * @return a list of UPI payment responses[cite: 47]
     */
    @Override
    public List<UpiPaymentResponse> getUpiTransactions(
            String upiId) {

        return upiRepository
                .findBySenderUpiIdOrReceiverUpiId(
                        upiId,
                        upiId)
                .stream()
                .map(this::map)
                .toList();
    }

    /**
     * Generates a mini-statement of recent transactions for an account[cite: 47].
     *
     * @param accountNumber the account number[cite: 47]
     * @return a list of recent transaction responses[cite: 47]
     */
    @Override
    public List<TransactionResponse> getMiniStatement(
            String accountNumber) {

        List<BankTransaction> list =
                bankRepository.findByFromAccountOrToAccount(
                        accountNumber,
                        accountNumber);

        Collections.reverse(list);

        return list.stream()
                .limit(10)
                .map(this::map)
                .toList();
    }

    /**
     * Maps a BankTransaction entity to a TransactionResponse DTO[cite: 47].
     *
     * @param txn the BankTransaction entity[cite: 47]
     * @return the TransactionResponse DTO[cite: 47]
     */
    private TransactionResponse map(BankTransaction txn) {

        return TransactionResponse.builder()
                .transactionReference(txn.getTransactionReference())
                .fromAccount(txn.getFromAccount())
                .toAccount(txn.getToAccount())
                .amount(txn.getAmount())
                .transactionType(txn.getTransactionType())
                .transactionStatus(txn.getTransactionStatus())
                .build();
    }

    /**
     * Maps a UpiTransaction entity to a UpiPaymentResponse DTO[cite: 47].
     *
     * @param txn the UpiTransaction entity[cite: 47]
     * @return the UpiPaymentResponse DTO[cite: 47]
     */
    private UpiPaymentResponse map(
            UpiTransaction txn) {

        return UpiPaymentResponse.builder()
                .transactionReference(txn.getTransactionReference())
                .senderUpiId(txn.getSenderUpiId())
                .receiverUpiId(txn.getReceiverUpiId())
                .amount(txn.getAmount())
                .status(txn.getStatus().name())
                .message("Fetched Successfully")
                .build();
    }
}