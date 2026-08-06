package com.bank.bank_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Data Transfer Object representing a request to register a new UPI ID[cite: 9].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
@Data
public class RegisterUpiRequest {

    @NotBlank
    private String accountNumber;

    @NotBlank
    private String upiId;

    @NotBlank
    private String provider;
}