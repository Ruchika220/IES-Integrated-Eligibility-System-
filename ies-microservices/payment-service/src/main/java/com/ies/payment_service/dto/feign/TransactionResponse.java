package com.ies.payment_service.dto.feign;

import java.math.BigDecimal;

import com.ies.payment_service.enums.TransactionStatus;
import com.ies.payment_service.enums.TransactionType;

import lombok.Builder;
import lombok.Data;

/**
 * Data Transfer Object representing the transaction response details retrieved via Feign clients.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Data
@Builder
public class TransactionResponse {

    /** The unique transaction reference tracking code. */
    private String transactionReference;

    /** The source account identifier or number involved in the transaction. */
    private String fromAccount;

    /** The destination account identifier or number receiving the funds. */
    private String toAccount;

    /** The monetary amount associated with the transaction. */
    private BigDecimal amount;

    /** The type classification of the transaction. */
    private TransactionType transactionType;

    /** The current execution status of the transaction. */
    private TransactionStatus transactionStatus;
}