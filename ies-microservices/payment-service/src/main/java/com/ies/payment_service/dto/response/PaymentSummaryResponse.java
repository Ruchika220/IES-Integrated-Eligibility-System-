package com.ies.payment_service.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.ies.payment_service.enums.PaymentMode;
import com.ies.payment_service.enums.PaymentStatus;

import lombok.*;

/**
 * Data Transfer Object representing a comprehensive summary of a processed payment.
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
public class PaymentSummaryResponse {

    /** The unique payment reference tracking code. */
    private String paymentReference;

    /** The application number associated with the payment summary. */
    private String applicationNumber;

    /** The monetary processing fee amount. */
    private BigDecimal processingFee;

    /** The current execution status of the payment. */
    private PaymentStatus paymentStatus;

    /** The payment mode or method utilized. */
    private PaymentMode paymentMethod;

    /** The external bank transaction reference identifier. */
    private String bankTransactionReference;

    /** The timestamp indicating when the payment was successfully completed. */
    private LocalDateTime paidAt;

}