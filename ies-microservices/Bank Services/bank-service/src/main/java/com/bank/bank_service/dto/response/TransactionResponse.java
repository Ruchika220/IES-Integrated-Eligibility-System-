package com.bank.bank_service.dto.response;

import java.math.BigDecimal;

import com.bank.bank_service.enums.TransactionStatus;
import com.bank.bank_service.enums.TransactionType;

import lombok.Builder;
import lombok.Data;

/**
 * Data Transfer Object representing the response details of a bank transaction[cite: 15].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
@Data
@Builder
public class TransactionResponse {

    private String transactionReference;

    private String fromAccount;

    private String toAccount;

    private BigDecimal amount;

    private TransactionType transactionType;

    private TransactionStatus transactionStatus;
}