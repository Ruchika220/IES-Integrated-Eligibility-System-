package com.bank.bank_service.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Data Transfer Object representing a request to execute a UPI payment[cite: 13].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
@Data
public class UpiPaymentRequest {

    @NotBlank
    private String senderUpiId;

    @NotBlank
    private String receiverUpiId;

    @NotBlank
    private String upiPin;

    @NotNull
    @DecimalMin("1.00")
    private BigDecimal amount;

    private String remarks;
}