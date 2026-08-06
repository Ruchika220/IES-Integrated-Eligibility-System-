package com.bank.bank_service.dto.response;

import java.math.BigDecimal;

import com.bank.bank_service.enums.AccountStatus;
import com.bank.bank_service.enums.AccountType;

import lombok.Builder;
import lombok.Data;

/**
 * Data Transfer Object representing the response details of a bank account[cite: 14].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
@Data
@Builder
public class AccountResponse {

    private String accountNumber;

    private String accountHolderName;

    private String bankName;

    private String ifscCode;

    private AccountType accountType;

    private BigDecimal balance;

    private AccountStatus status;
}