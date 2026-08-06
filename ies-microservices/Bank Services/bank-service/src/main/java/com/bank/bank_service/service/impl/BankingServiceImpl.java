package com.bank.bank_service.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.bank_service.dto.request.CreditRequest;
import com.bank.bank_service.dto.request.DebitRequest;
import com.bank.bank_service.dto.request.TransferRequest;
import com.bank.bank_service.dto.response.TransactionResponse;
import com.bank.bank_service.entity.BankAccount;
import com.bank.bank_service.entity.BankTransaction;
import com.bank.bank_service.enums.AccountStatus;
import com.bank.bank_service.enums.PaymentMode;
import com.bank.bank_service.enums.TransactionStatus;
import com.bank.bank_service.enums.TransactionType;
import com.bank.bank_service.exception.AccountBlockedException;
import com.bank.bank_service.exception.AccountNotFoundException;
import com.bank.bank_service.exception.InsufficientBalanceException;
import com.bank.bank_service.repository.BankAccountRepository;
import com.bank.bank_service.repository.BankTransactionRepository;
import com.bank.bank_service.service.BankingService;
import com.bank.bank_service.util.TransactionReferenceGenerator;

import lombok.RequiredArgsConstructor;

/**
 * Service implementation for processing core banking transactions[cite: 46].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
@Service
@RequiredArgsConstructor
@Transactional
public class BankingServiceImpl implements BankingService {

    private final BankAccountRepository accountRepository;
    private final BankTransactionRepository transactionRepository;

    /**
     * Debits funds from a bank account[cite: 46].
     *
     * @param request the debit transaction request details[cite: 46]
     * @return the transaction response details[cite: 46]
     */
    @Override
    public TransactionResponse debit(DebitRequest request) {

        BankAccount account = getActiveAccount(request.getAccountNumber());

        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance.");
        }

        account.setBalance(
                account.getBalance().subtract(request.getAmount()));

        accountRepository.save(account);

        BankTransaction transaction = BankTransaction.builder()
                .transactionReference(TransactionReferenceGenerator.generate())
                .fromAccount(account.getAccountNumber())
                .toAccount(account.getAccountNumber())
                .amount(request.getAmount())
                .paymentMode(request.getPaymentMode())
                .transactionType(TransactionType.DEBIT)
                .transactionStatus(TransactionStatus.SUCCESS)
                .remarks(request.getRemarks())
                .build();

        transactionRepository.save(transaction);

        return map(transaction);
    }

    /**
     * Credits funds to a bank account[cite: 46].
     *
     * @param request the credit transaction request details[cite: 46]
     * @return the transaction response details[cite: 46]
     */
    @Override
    public TransactionResponse credit(CreditRequest request) {

        BankAccount account = getActiveAccount(request.getAccountNumber());

        account.setBalance(
                account.getBalance().add(request.getAmount()));

        accountRepository.save(account);

        BankTransaction transaction = BankTransaction.builder()
                .transactionReference(TransactionReferenceGenerator.generate())
                .fromAccount(account.getAccountNumber())
                .toAccount(account.getAccountNumber())
                .amount(request.getAmount())
                .paymentMode(request.getPaymentMode())
                .transactionType(TransactionType.CREDIT)
                .transactionStatus(TransactionStatus.SUCCESS)
                .remarks(request.getRemarks())
                .build();

        transactionRepository.save(transaction);

        return map(transaction);
    }

    /**
     * Transfers funds between bank accounts[cite: 46].
     *
     * @param request the transfer request details[cite: 46]
     * @return the transaction response details[cite: 46]
     */
    @Override
    public TransactionResponse transfer(TransferRequest request) {

        BankAccount sender = getActiveAccount(request.getFromAccount());

        BankAccount receiver = getActiveAccount(request.getToAccount());

        if (sender.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance.");
        }

        sender.setBalance(
                sender.getBalance().subtract(request.getAmount()));

        receiver.setBalance(
                receiver.getBalance().add(request.getAmount()));

        accountRepository.save(sender);
        accountRepository.save(receiver);

        BankTransaction transaction = BankTransaction.builder()
                .transactionReference(TransactionReferenceGenerator.generate())
                .fromAccount(sender.getAccountNumber())
                .toAccount(receiver.getAccountNumber())
                .amount(request.getAmount())
                .paymentMode(PaymentMode.BANK_TRANSFER)
                .transactionType(TransactionType.TRANSFER)
                .transactionStatus(TransactionStatus.SUCCESS)
                .remarks(request.getRemarks())
                .build();

        transactionRepository.save(transaction);

        return map(transaction);
    }

    /**
     * Retrieves an active bank account by account number or throws an exception[cite: 46].
     *
     * @param accountNumber the account number[cite: 46]
     * @return the active BankAccount entity[cite: 46]
     */
    private BankAccount getActiveAccount(String accountNumber) {

        BankAccount account = accountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new AccountNotFoundException("Account not found."));

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new AccountBlockedException("Account is not active.");
        }

        return account;
    }

    /**
     * Maps a BankTransaction entity to a TransactionResponse DTO[cite: 46].
     *
     * @param transaction the BankTransaction entity[cite: 46]
     * @return the TransactionResponse DTO[cite: 46]
     */
    private TransactionResponse map(BankTransaction transaction) {

        return TransactionResponse.builder()
                .transactionReference(transaction.getTransactionReference())
                .fromAccount(transaction.getFromAccount())
                .toAccount(transaction.getToAccount())
                .amount(transaction.getAmount())
                .transactionType(transaction.getTransactionType())
                .transactionStatus(transaction.getTransactionStatus())
                .build();
    }
}