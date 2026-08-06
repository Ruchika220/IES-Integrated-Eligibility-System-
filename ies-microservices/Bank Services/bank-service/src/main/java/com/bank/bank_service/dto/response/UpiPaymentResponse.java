package com.bank.bank_service.dto.response;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Data;

/**
 * Data Transfer Object representing the response details of a UPI payment transaction[cite: 16].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
@Data
@Builder
public class UpiPaymentResponse {

    private String transactionReference;

    private String senderUpiId;

    private String receiverUpiId;

    private BigDecimal amount;

    private String status;

    private String message;
}