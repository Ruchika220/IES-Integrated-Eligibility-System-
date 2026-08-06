package com.ies.benefit_service.dto.feign;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object representing a fund transfer request payload.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransferRequest {

    /** The source account identifier from which funds are debited. */
    @NotBlank
    private String fromAccount;

    /** The destination account identifier to which funds are credited. */
    @NotBlank
    private String toAccount;

    /** The monetary amount to transfer. Must be at least 1.00. */
    @NotNull
    @DecimalMin("1.00")
    private BigDecimal amount;

    /** Optional remarks or notes associated with the transfer. */
    private String remarks;
}