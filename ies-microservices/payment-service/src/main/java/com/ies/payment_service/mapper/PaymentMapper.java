package com.ies.payment_service.mapper;

import org.springframework.stereotype.Component;

import com.ies.payment_service.dto.response.PaymentResponse;
import com.ies.payment_service.dto.response.PaymentSummaryResponse;
import com.ies.payment_service.entity.PaymentTransaction;

/**
 * Mapper component responsible for converting payment transaction entities into response DTOs.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Component
public class PaymentMapper {

    /**
     * Converts a {@link PaymentTransaction} entity into a {@link PaymentResponse} DTO.
     *
     * @payment the payment transaction entity
     * @return the mapped {@link PaymentResponse}
     */
    public PaymentResponse toResponse(PaymentTransaction payment) {

        return PaymentResponse.builder()
                .paymentReference(payment.getPaymentReference())
                .applicationNumber(payment.getApplicationNumber())
                .processingFee(payment.getProcessingFee())
                .paymentStatus(payment.getPaymentStatus())
                .paymentToken(payment.getPaymentToken())
                .tokenExpiry(payment.getTokenExpiry())
                .build();
    }

    /**
     * Converts a {@link PaymentTransaction} entity into a {@link PaymentSummaryResponse} DTO.
     *
     * @payment the payment transaction entity
     * @return the mapped {@link PaymentSummaryResponse}
     */
    public PaymentSummaryResponse toSummary(PaymentTransaction payment) {

        return PaymentSummaryResponse.builder()
                .paymentReference(payment.getPaymentReference())
                .applicationNumber(payment.getApplicationNumber())
                .processingFee(payment.getProcessingFee())
                .paymentStatus(payment.getPaymentStatus())
                .paymentMethod(payment.getPaymentMethod())
                .bankTransactionReference(payment.getBankTransactionReference())
                .paidAt(payment.getPaidAt())
                .build();
    }

}