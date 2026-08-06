package com.bank.bank_service.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.bank_service.dto.request.RegisterUpiRequest;
import com.bank.bank_service.dto.request.SetUpiPinRequest;
import com.bank.bank_service.dto.request.TransferRequest;
import com.bank.bank_service.dto.request.UpiPaymentRequest;
import com.bank.bank_service.dto.response.TransactionResponse;
import com.bank.bank_service.dto.response.UpiPaymentResponse;
import com.bank.bank_service.dto.response.UpiResponse;
import com.bank.bank_service.entity.BankAccount;
import com.bank.bank_service.entity.UpiAccount;
import com.bank.bank_service.entity.UpiTransaction;
import com.bank.bank_service.enums.AccountStatus;
import com.bank.bank_service.enums.UpiStatus;
import com.bank.bank_service.enums.UpiTransactionStatus;
import com.bank.bank_service.exception.AccountBlockedException;
import com.bank.bank_service.exception.AccountNotFoundException;
import com.bank.bank_service.exception.UpiAlreadyExistsException;
import com.bank.bank_service.exception.UpiNotFoundException;
import com.bank.bank_service.repository.BankAccountRepository;
import com.bank.bank_service.repository.UpiAccountRepository;
import com.bank.bank_service.repository.UpiTransactionRepository;
import com.bank.bank_service.service.BankingService;
import com.bank.bank_service.service.UpiService;
import com.bank.bank_service.util.TransactionReferenceGenerator;

import lombok.RequiredArgsConstructor;

/**
 * Service implementation for managing UPI registration, PIN setup, and payments[cite: 48].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
@Service
@RequiredArgsConstructor
@Transactional
public class UpiServiceImpl implements UpiService {

    private final UpiAccountRepository upiRepository;
    private final BankAccountRepository accountRepository;
    private final BankingService bankingService;

    private final UpiTransactionRepository upiTransactionRepository;

    /**
     * Registers a new UPI ID[cite: 48].
     *
     * @param request the UPI registration details[cite: 48]
     * @return the UPI response details[cite: 48]
     */
    @Override
    public UpiResponse register(RegisterUpiRequest request) {

        if (upiRepository.existsByUpiId(request.getUpiId())) {
            throw new UpiAlreadyExistsException("UPI ID already exists.");
        }

        BankAccount account = accountRepository
                .findByAccountNumber(request.getAccountNumber())
                .orElseThrow(() ->
                        new AccountNotFoundException("Bank account not found."));

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new AccountBlockedException("Bank account is not active.");
        }

        UpiAccount upi = UpiAccount.builder()
                .upiId(request.getUpiId())
                .accountNumber(account.getAccountNumber())
                .provider(request.getProvider())
                .upiPin("")
                .status(UpiStatus.ACTIVE)
                .build();

        upiRepository.save(upi);

        return map(upi);
    }

    /**
     * Sets or updates the UPI PIN[cite: 48].
     *
     * @param request the UPI PIN configuration details[cite: 48]
     * @return the UPI response details[cite: 48]
     */
    @Override
    public UpiResponse setPin(SetUpiPinRequest request) {

        UpiAccount upi = upiRepository.findByUpiId(request.getUpiId())
                .orElseThrow(() ->
                        new UpiNotFoundException("UPI ID not found."));

        // For simulation only.
        // Later we'll encrypt using BCrypt.
        upi.setUpiPin(request.getUpiPin());

        upiRepository.save(upi);

        return map(upi);
    }

    /**
     * Retrieves UPI details by UPI ID[cite: 48].
     *
     * @param upiId the UPI identifier[cite: 48]
     * @return the UPI response details[cite: 48]
     */
    @Override
    @Transactional(readOnly = true)
    public UpiResponse getByUpiId(String upiId) {

        UpiAccount upi = upiRepository.findByUpiId(upiId)
                .orElseThrow(() ->
                        new UpiNotFoundException("UPI ID not found."));

        return map(upi);
    }

    /**
     * Maps a UpiAccount entity to a UpiResponse DTO[cite: 48].
     *
     * @param upi the UpiAccount entity[cite: 48]
     * @return the UpiResponse DTO[cite: 48]
     */
    private UpiResponse map(UpiAccount upi) {

        return UpiResponse.builder()
                .upiId(upi.getUpiId())
                .accountNumber(upi.getAccountNumber())
                .provider(upi.getProvider())
                .status(upi.getStatus())
                .build();
    }
    
    /**
     * Executes a payment transaction via UPI[cite: 48].
     *
     * @param request the UPI payment request details[cite: 48]
     * @return the UPI payment response details[cite: 48]
     */
    @Override
    @Transactional
    public UpiPaymentResponse pay(UpiPaymentRequest request) {

        // Sender UPI
        UpiAccount sender = upiRepository.findByUpiId(request.getSenderUpiId())
                .orElseThrow(() ->
                        new UpiNotFoundException("Sender UPI ID not found."));

        // Receiver UPI
        UpiAccount receiver = upiRepository.findByUpiId(request.getReceiverUpiId())
                .orElseThrow(() ->
                        new UpiNotFoundException("Receiver UPI ID not found."));

        // Status Validation
        if (sender.getStatus() != UpiStatus.ACTIVE) {
            throw new RuntimeException("Sender UPI is blocked.");
        }

        if (receiver.getStatus() != UpiStatus.ACTIVE) {
            throw new RuntimeException("Receiver UPI is blocked.");
        }

        // PIN Validation
        if (!sender.getUpiPin().equals(request.getUpiPin())) {
            throw new RuntimeException("Invalid UPI PIN.");
        }

        // Prepare Bank Transfer
        TransferRequest transferRequest = new TransferRequest();

        transferRequest.setFromAccount(sender.getAccountNumber());
        transferRequest.setToAccount(receiver.getAccountNumber());
        transferRequest.setAmount(request.getAmount());
        transferRequest.setRemarks(request.getRemarks());

        // Call Banking Layer
        TransactionResponse bankResponse =
                bankingService.transfer(transferRequest);

        // Save UPI Transaction
        UpiTransaction transaction = UpiTransaction.builder()
                .transactionReference(TransactionReferenceGenerator.generate())
                .senderUpiId(sender.getUpiId())
                .receiverUpiId(receiver.getUpiId())
                .amount(request.getAmount())
                .status(UpiTransactionStatus.SUCCESS)
                .remarks(request.getRemarks())
                .bankTransactionReference(bankResponse.getTransactionReference())
                .build();

        upiTransactionRepository.save(transaction);

        return UpiPaymentResponse.builder()
                .transactionReference(transaction.getTransactionReference())
                .senderUpiId(sender.getUpiId())
                .receiverUpiId(receiver.getUpiId())
                .amount(transaction.getAmount())
                .status(transaction.getStatus().name())
                .message("UPI Payment Successful")
                .build();
    }
}