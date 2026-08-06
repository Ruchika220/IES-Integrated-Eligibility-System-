package com.ies.application_service.dto.feign;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.ies.application_service.enums.PaymentStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object representing the response details of a payment initialization.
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
public class PaymentResponse {

    /** The unique payment reference tracking code. */
    private String paymentReference;

    /** The application number linked to the payment. */
    private String applicationNumber;

    /** The processing fee amount required for the payment. */
    private BigDecimal processingFee;

    /** The current status of the payment. */
    private PaymentStatus paymentStatus;

    /** The secure payment token generated for the transaction. */
    private String paymentToken;

    /** The expiration timestamp for the payment token. */
    private LocalDateTime tokenExpiry;

}