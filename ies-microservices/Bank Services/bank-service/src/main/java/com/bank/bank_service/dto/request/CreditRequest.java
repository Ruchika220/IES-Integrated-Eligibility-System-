package com.bank.bank_service.dto.request;

import java.math.BigDecimal;

import com.bank.bank_service.enums.PaymentMode;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Data Transfer Object representing a request to credit funds into an account[cite: 7].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
@Data
public class CreditRequest {

    @NotBlank
    private String accountNumber;

    @NotNull
    @DecimalMin("1.00")
    private BigDecimal amount;

    @NotNull
    private PaymentMode paymentMode;

    private String remarks;
}