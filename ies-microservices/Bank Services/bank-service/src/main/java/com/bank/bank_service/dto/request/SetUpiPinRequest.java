package com.bank.bank_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * Data Transfer Object representing a request to set or update a UPI PIN[cite: 10].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
@Data
public class SetUpiPinRequest {

    @NotBlank
    private String upiId;

    @Pattern(regexp = "\\d{4,6}")
    private String upiPin;
}