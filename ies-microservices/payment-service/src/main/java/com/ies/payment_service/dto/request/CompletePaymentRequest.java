package com.ies.payment_service.dto.request;

import com.ies.payment_service.enums.PaymentMode;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object representing a request to complete an ongoing payment transaction.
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
public class CompletePaymentRequest {

    /** The payment mode selected to complete the transaction. */
    private PaymentMode paymentMode;

    // UPI
    /** The sender's UPI identification address used for UPI payments. */
    private String senderUpiId;
    /** The secure UPI PIN used for authorizing the transaction. */
    private String upiPin;

    // Net Banking
    /** The bank account number used for net banking payments. */
    private String accountNumber;

}