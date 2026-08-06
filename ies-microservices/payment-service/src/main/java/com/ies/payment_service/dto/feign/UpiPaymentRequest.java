package com.ies.payment_service.dto.feign;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Data Transfer Object representing a UPI payment initiation request.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Data
public class UpiPaymentRequest {

    /** The sender's UPI identification address. */
    @NotBlank
    private String senderUpiId;

    /** The receiver's UPI identification address. */
    @NotBlank
    private String receiverUpiId;

    /** The secure UPI PIN used for authorizing the transaction. */
    @NotBlank
    private String upiPin;

    /** The monetary amount for the UPI payment. Must be at least 1.00. */
    @NotNull
    @DecimalMin("1.00")
    private BigDecimal amount;

    /** Optional remarks or description for the UPI payment. */
    private String remarks;
}