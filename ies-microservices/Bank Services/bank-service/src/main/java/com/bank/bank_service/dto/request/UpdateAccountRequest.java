package com.bank.bank_service.dto.request;

import com.bank.bank_service.enums.AccountStatus;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Data Transfer Object representing a request to update an existing bank account[cite: 12].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
@Data
public class UpdateAccountRequest {

    @NotBlank
    private String accountHolderName;

    @NotBlank
    private String ifscCode;

    private AccountStatus status;
}