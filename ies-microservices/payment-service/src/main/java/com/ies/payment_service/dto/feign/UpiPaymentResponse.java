package com.ies.payment_service.dto.feign;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Data;

/**
 * Data Transfer Object representing the response details of a processed UPI payment.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Data
@Builder
public class UpiPaymentResponse {

    /** The unique transaction reference tracking code for the UPI payment. */
    private String transactionReference;

    /** The sender's UPI identification address. */
    private String senderUpiId;

    /** The receiver's UPI identification address. */
    private String receiverUpiId;

    /** The monetary amount involved in the UPI transaction. */
    private BigDecimal amount;

    /** The processing status string of the UPI payment. */
    private String status;

    /** Informational message regarding the payment result. */
    private String message;
}