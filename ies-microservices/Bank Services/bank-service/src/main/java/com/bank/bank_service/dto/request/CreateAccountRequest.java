package com.bank.bank_service.dto.request;

import java.math.BigDecimal;

import com.bank.bank_service.enums.AccountType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Data Transfer Object representing a request to create a new bank account[cite: 6].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
@Data
public class CreateAccountRequest {

    @NotBlank
    private String accountHolderName;

    @NotBlank
    private String bankName;

    @NotBlank
    private String ifscCode;

    @NotNull
    private AccountType accountType;

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal openingBalance;
}