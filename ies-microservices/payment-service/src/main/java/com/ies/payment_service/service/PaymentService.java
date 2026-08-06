package com.ies.payment_service.service;

import java.util.List;

import com.ies.payment_service.dto.request.CompletePaymentRequest;
import com.ies.payment_service.dto.response.PaymentResponse;
import com.ies.payment_service.dto.response.PaymentSummaryResponse;

/**
 * Service interface defining business operations for payment processing,
 * payment link generation, payment retrieval, and transaction completion.
 *
 * <p>
 * This service provides operations for initiating payments, retrieving payment
 * information, completing payment transactions, regenerating payment links,
 * and retrieving payment records associated with applications.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface PaymentService {

    /**
     * Initiates a new payment transaction for the specified application.
     *
     * <p>
     * This operation creates a new payment transaction and generates the
     * required payment details for the specified application.
     * </p>
     *
     * @param applicationNumber the unique application reference number
     * @return a {@link PaymentResponse} containing payment initialization
     *         and payment link details
     */
    PaymentResponse initiatePayment(
            String applicationNumber);

    /**
     * Retrieves a summary of the payment associated with the given payment token.
     *
     * <p>
     * The payment token is used to identify the payment transaction and
     * retrieve its current payment status and related details.
     * </p>
     *
     * @param paymentToken the unique payment token
     * @return a {@link PaymentSummaryResponse} containing the payment summary
     *         details
     */
    PaymentSummaryResponse getPayment(
            String paymentToken);

    /**
     * Completes an ongoing payment transaction using the provided payment
     * completion details.
     *
     * <p>
     * This operation processes the payment using the payment token and
     * updates the transaction with the details provided in the request.
     * </p>
     *
     * @param paymentToken the unique payment token
     * @param request      the {@link CompletePaymentRequest} containing
     *                     payment completion details
     * @return a {@link PaymentSummaryResponse} containing the completed
     *         payment transaction details
     */
    PaymentSummaryResponse completePayment(
            String paymentToken,
            CompletePaymentRequest request);

    /**
     * Regenerates a payment link for the specified application.
     *
     * <p>
     * This operation generates a new payment link when the existing payment
     * link has expired or when a new payment link is required.
     * </p>
     *
     * @param applicationNumber the unique application reference number
     * @return a {@link PaymentResponse} containing the regenerated payment
     *         link details
     */
    PaymentResponse regeneratePaymentLink(
            String applicationNumber);

    /**
     * Retrieves the payment associated with a specific application number.
     *
     * @param applicationNumber the unique application reference number
     * @return a {@link PaymentSummaryResponse} containing the payment summary
     *         details for the specified application
     */
    PaymentSummaryResponse getPaymentByApplicationNumber(
            String applicationNumber);

    /**
     * Retrieves all payment transactions.
     *
     * @return a list of {@link PaymentSummaryResponse} objects containing
     *         summary details of all payment transactions
     */
    List<PaymentSummaryResponse> getAllPayments();
}