package com.ies.payment_service.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ies.payment_service.dto.feign.ApplicationSummaryResponse;
import com.ies.payment_service.dto.feign.EmailRequest;
import com.ies.payment_service.dto.feign.TransactionResponse;
import com.ies.payment_service.dto.feign.TransferRequest;
import com.ies.payment_service.dto.feign.UpdateApplicationStatusRequest;
import com.ies.payment_service.dto.feign.UpiPaymentRequest;
import com.ies.payment_service.dto.feign.UpiPaymentResponse;
import com.ies.payment_service.dto.request.CompletePaymentRequest;
import com.ies.payment_service.dto.response.PaymentResponse;
import com.ies.payment_service.dto.response.PaymentSummaryResponse;
import com.ies.payment_service.entity.PaymentTransaction;
import com.ies.payment_service.enums.ApplicationStatus;
import com.ies.payment_service.enums.PaymentMode;
import com.ies.payment_service.enums.PaymentStatus;
import com.ies.payment_service.enums.TransactionStatus;
import com.ies.payment_service.exception.ResourceNotFoundException;
import com.ies.payment_service.feign.ApplicationFeignClient;
import com.ies.payment_service.feign.BankFeignClient;
import com.ies.payment_service.feign.NotificationFeignClient;
import com.ies.payment_service.mapper.PaymentMapper;
import com.ies.payment_service.repository.PaymentRepository;
import com.ies.payment_service.service.PaymentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service implementation for managing payment processing operations.
 *
 * <p>
 * This service handles payment initiation, payment completion through UPI
 * and Net Banking, payment link generation and regeneration, payment status
 * management, application status updates, and payment-related email
 * notifications.
 * </p>
 *
 * <p>
 * The service communicates with the Application Service, Bank Service, and
 * Notification Service through Feign clients to coordinate the complete
 * payment workflow.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final ApplicationFeignClient applicationFeignClient;
    private final BankFeignClient bankFeignClient;
    private final NotificationFeignClient notificationFeignClient;

    @Value("classpath:templates/payment-initiated.html")
    private Resource paymentInitiatedTemplate;

    @Value("classpath:templates/payment-success.html")
    private Resource paymentSuccessTemplate;

    @Value("classpath:templates/payment-failed.html")
    private Resource paymentFailedTemplate;

    @Value("${frontend.base-url}")
    private String frontendBaseUrl;

    private static final BigDecimal PROCESSING_FEE = new BigDecimal("100.00");
    
    @Value("${gov.upi}")
    private String GOVERNMENT_UPI_ID;
    
    @Value("${gov.account}")
    private String GOVERNMENT_ACCOUNT_NUMBER;
    
    private static final int TOKEN_EXPIRY_MINUTES = 30;

    /**
     * Reads the contents of an email template resource.
     *
     * @param resource the Spring {@link Resource} containing the email template
     * @return the template contents as a UTF-8 encoded string
     * @throws ResourceNotFoundException if the template cannot be read
     */
    private String readTemplate(Resource resource) {
        try (java.io.InputStream inputStream = resource.getInputStream()) {
            return new String(
                    inputStream.readAllBytes(),
                    java.nio.charset.StandardCharsets.UTF_8);
        } catch (java.io.IOException e) {
            log.error(
                    "Failed to read email template from system storage: {}",
                    e.getMessage(),
                    e);

            throw new ResourceNotFoundException(
                    "Failed to read email template from system storage");
        }
    }

    /**
     * Initiates a new payment transaction for the specified application.
     *
     * <p>
     * The method validates that a payment has not already been initiated,
     * retrieves the application summary, verifies that the application is in
     * the submitted state, creates a payment transaction, updates the
     * application status, and sends a payment initiation email to the citizen.
     * </p>
     *
     * @param applicationNumber the unique application reference number
     * @return a {@link PaymentResponse} containing payment initialization
     *         and payment link details
     * @throws IllegalArgumentException if a payment has already been initiated
     *         for the application
     * @throws ResourceNotFoundException if the application cannot be found
     * @throws IllegalStateException if the application is not in the submitted state
     */
    @Override
    public PaymentResponse initiatePayment(String applicationNumber) {
        log.info(
                "Initiating payment process for application number: {}",
                applicationNumber);

        if (paymentRepository.existsByApplicationNumber(applicationNumber)) {
            log.warn(
                    "Payment already initiated for application number: {}",
                    applicationNumber);

            throw new IllegalArgumentException(
                    "Payment already initiated.");
        }

        ApplicationSummaryResponse summary;

        try {
            summary = applicationFeignClient
                    .getApplicationSummary(applicationNumber);

            log.debug(
                    "Successfully fetched application summary for: {}",
                    applicationNumber);

        } catch (Exception e) {
            log.error(
                    "Exception while calling Application Service for application number {}: {}",
                    applicationNumber,
                    e.getMessage(),
                    e);

            throw e;
        }

        if (summary == null || summary.getApplication() == null) {
            log.warn(
                    "Application summary or details not found for application number: {}",
                    applicationNumber);

            throw new ResourceNotFoundException(
                    "Application not found.");
        }

        if (summary.getApplication().getStatus() != ApplicationStatus.SUBMITTED) {
            log.warn(
                    "Application status is not SUBMITTED. Current status: {}",
                    summary.getApplication().getStatus());

            throw new IllegalStateException(
                    "Application is not Submitted.");
        }

        PaymentTransaction payment = new PaymentTransaction();

        payment.setApplicationId(
                summary.getApplication().getId());

        payment.setApplicationNumber(
                summary.getApplication().getApplicationNumber());

        payment.setPaymentReference(
                "PAY-" + UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase());

        payment.setProcessingFee(PROCESSING_FEE);
        payment.setPaymentStatus(PaymentStatus.PENDING);

        payment.setPaymentToken(
                "PAY-"
                        + summary.getApplication().getApplicationNumber()
                        + "-"
                        + (int) (Math.random() * 9000 + 1000));

        payment.setTokenExpiry(
                LocalDateTime.now()
                        .plusMinutes(TOKEN_EXPIRY_MINUTES));

        paymentRepository.save(payment);

        log.info(
                "Payment transaction record saved with reference: {}",
                payment.getPaymentReference());

        UpdateApplicationStatusRequest updateStatusRequest =
                UpdateApplicationStatusRequest.builder()
                        .status(ApplicationStatus.PAYMENT_PROCESSING)
                        .build();

        applicationFeignClient.updateApplicationStatus(
                payment.getApplicationNumber(),
                updateStatusRequest);

        log.info(
                "Updated application status to PAYMENT_PROCESSING for: {}",
                payment.getApplicationNumber());

        try {
            String citizenEmail =
                    summary.getApplication().getCitizen().getEmail();

            String citizenName =
                    summary.getApplication().getCitizen().getFullName();

            String paymentLink =
                    frontendBaseUrl
                            + "/pay/"
                            + payment.getPaymentToken();

            String regenerateLink =
                    frontendBaseUrl
                            + "/regenerate/"
                            + applicationNumber;

            String emailBody =
                    readTemplate(paymentInitiatedTemplate)
                            .replace("{{name}}", citizenName)
                            .replace(
                                    "{{applicationNumber}}",
                                    payment.getApplicationNumber())
                            .replace(
                                    "{{processingFee}}",
                                    payment.getProcessingFee().toString())
                            .replace(
                                    "{{paymentLink}}",
                                    paymentLink)
                            .replace(
                                    "{{regenerateLink}}",
                                    regenerateLink);

            log.info(
                    "Sending payment initiated email to citizen: {}",
                    citizenEmail);

            notificationFeignClient.sendEmail(
                    EmailRequest.builder()
                            .to(citizenEmail)
                            .subject(
                                    "IES Payment Initiated - "
                                            + payment.getApplicationNumber())
                            .body(emailBody)
                            .build());
        } catch (Exception e) {
            log.error(
                    "Failed to send payment initiated email for application {}: {}",
                    payment.getApplicationNumber(),
                    e.getMessage(),
                    e);
        }

        return paymentMapper.toResponse(payment);
    }

    /**
     * Completes an ongoing payment transaction using the specified payment mode.
     *
     * <p>
     * The payment token is validated before the transaction is processed.
     * Depending on the selected payment mode, the payment is routed through
     * either UPI or Net Banking.
     * </p>
     *
     * @param paymentToken the unique payment token
     * @param request      the {@link CompletePaymentRequest} containing
     *                     payment completion details
     * @return a {@link PaymentSummaryResponse} containing the completed
     *         payment summary
     */
    @Override
    public PaymentSummaryResponse completePayment(
            String paymentToken,
            CompletePaymentRequest request) {

        log.info(
                "Attempting to complete payment using token: {}",
                paymentToken);

        PaymentTransaction payment =
                getValidPayment(paymentToken);

        int startIndex =
                paymentToken.indexOf('-') + 1;

        int endIndex =
                paymentToken.lastIndexOf('-');

        String applicationNumber =
                paymentToken.substring(
                        startIndex,
                        endIndex);

        return switch (request.getPaymentMode()) {
            case UPI ->
                    payByUpi(
                            payment,
                            request,
                            applicationNumber);

            case NET_BANKING ->
                    payByNetBanking(
                            payment,
                            request,
                            applicationNumber);
        };
    }

    /**
     * Processes a payment transaction using UPI.
     *
     * @param payment           the payment transaction entity
     * @param request           the payment completion request containing
     *                          UPI credentials
     * @param applicationNumber the associated application reference number
     * @return a {@link PaymentSummaryResponse} containing the payment summary
     * @throws IllegalStateException if the UPI transaction fails
     */
    private PaymentSummaryResponse payByUpi(
            PaymentTransaction payment,
            CompletePaymentRequest request,
            String applicationNumber) {

        log.info(
                "Processing UPI payment for application number: {}",
                applicationNumber);

        UpiPaymentRequest upiRequest =
                new UpiPaymentRequest();

        upiRequest.setSenderUpiId(
                request.getSenderUpiId());

        upiRequest.setReceiverUpiId(
                GOVERNMENT_UPI_ID);

        upiRequest.setUpiPin(
                request.getUpiPin());

        upiRequest.setAmount(
                payment.getProcessingFee());

        upiRequest.setRemarks(
                "Processing fee for "
                        + payment.getApplicationNumber());

        UpiPaymentResponse response =
                bankFeignClient.pay(upiRequest);

        if (!"SUCCESS".equalsIgnoreCase(
                response.getStatus())) {

            log.warn(
                    "UPI payment failed for application {}. Reason: {}",
                    applicationNumber,
                    response.getMessage());

            payment.setPaymentStatus(
                    PaymentStatus.FAILED);

            paymentRepository.save(payment);

            sendPaymentFailedEmail(
                    payment,
                    applicationNumber,
                    response.getMessage());

            throw new IllegalStateException(
                    response.getMessage());
        }

        payment.setSenderUpiId(
                request.getSenderUpiId());

        processSuccessfulPayment(
                payment,
                response.getTransactionReference(),
                PaymentMode.UPI);

        return paymentMapper.toSummary(payment);
    }

    /**
     * Processes a payment transaction using Net Banking.
     *
     * @param payment           the payment transaction entity
     * @param request           the payment completion request containing
     *                          bank account details
     * @param applicationNumber the associated application reference number
     * @return a {@link PaymentSummaryResponse} containing the payment summary
     * @throws IllegalStateException if the bank transfer fails
     */
    private PaymentSummaryResponse payByNetBanking(
            PaymentTransaction payment,
            CompletePaymentRequest request,
            String applicationNumber) {

        log.info(
                "Processing Net Banking payment for application number: {}",
                applicationNumber);

        TransferRequest transferRequest =
                new TransferRequest();

        transferRequest.setFromAccount(
                request.getAccountNumber());

        transferRequest.setToAccount(
                GOVERNMENT_ACCOUNT_NUMBER);

        transferRequest.setAmount(
                payment.getProcessingFee());

        transferRequest.setRemarks(
                "Processing fee for "
                        + payment.getApplicationNumber());

        TransactionResponse response =
                bankFeignClient.transfer(
                        transferRequest);

        if (response.getTransactionStatus()
                != TransactionStatus.SUCCESS) {

            log.warn(
                    "Net Banking transfer failed for application number: {}",
                    applicationNumber);

            payment.setPaymentStatus(
                    PaymentStatus.FAILED);

            paymentRepository.save(payment);

            sendPaymentFailedEmail(
                    payment,
                    applicationNumber,
                    "Bank transfer failed.");

            throw new IllegalStateException(
                    "Bank transfer failed.");
        }

        processSuccessfulPayment(
                payment,
                response.getTransactionReference(),
                PaymentMode.NET_BANKING);

        return paymentMapper.toSummary(payment);
    }

    /**
     * Updates the payment and application states after a successful payment.
     *
     * <p>
     * The payment transaction is marked as successful, the bank transaction
     * reference is stored, the payment timestamp is recorded, and the related
     * application status is updated to {@link ApplicationStatus#PAYMENT_DONE}.
     * A payment success email is also sent to the citizen.
     * </p>
     *
     * @param payment              the payment transaction entity
     * @param transactionReference the external bank transaction reference
     * @param paymentMode          the payment mode used for the transaction
     */
    private void processSuccessfulPayment(
            PaymentTransaction payment,
            String transactionReference,
            PaymentMode paymentMode) {

        log.info(
                "Processing successful payment for application: {}. Bank Reference: {}",
                payment.getApplicationNumber(),
                transactionReference);

        payment.setPaymentMethod(paymentMode);
        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        payment.setBankTransactionReference(transactionReference);
        payment.setPaidAt(LocalDateTime.now());

        paymentRepository.save(payment);

        UpdateApplicationStatusRequest request =
                UpdateApplicationStatusRequest.builder()
                        .status(ApplicationStatus.PAYMENT_DONE)
                        .build();

        applicationFeignClient.updateApplicationStatus(
                payment.getApplicationNumber(),
                request);

        log.info(
                "Updated application status to PAYMENT_DONE for: {}",
                payment.getApplicationNumber());

        try {
            ApplicationSummaryResponse summary =
                    applicationFeignClient
                            .getApplicationSummary(
                                    payment.getApplicationNumber());

            String citizenEmail =
                    summary.getApplication()
                            .getCitizen()
                            .getEmail();

            String citizenName =
                    summary.getApplication()
                            .getCitizen()
                            .getFullName();

            String emailBody =
                    readTemplate(paymentSuccessTemplate)
                            .replace(
                                    "{{name}}",
                                    citizenName)
                            .replace(
                                    "{{applicationNumber}}",
                                    payment.getApplicationNumber())
                            .replace(
                                    "{{transactionReference}}",
                                    transactionReference)
                            .replace(
                                    "{{amount}}",
                                    payment.getProcessingFee()
                                            .toString());

            notificationFeignClient.sendEmail(
                    EmailRequest.builder()
                            .to(citizenEmail)
                            .subject(
                                    "IES Payment Successful - "
                                            + payment.getApplicationNumber())
                            .body(emailBody)
                            .build());

            log.info(
                    "Payment success email sent to citizen: {}",
                    citizenEmail);

        } catch (Exception e) {
            log.error(
                    "Failed to send payment success email for application {}: {}",
                    payment.getApplicationNumber(),
                    e.getMessage(),
                    e);
        }
    }

    /**
     * Validates that a payment token identifies an active, unexpired,
     * and incomplete payment transaction.
     *
     * @param paymentToken the unique payment token
     * @return the validated {@link PaymentTransaction} entity
     * @throws ResourceNotFoundException if no payment is found for the token
     * @throws IllegalStateException if the payment has already been completed
     *         or the payment token has expired
     */
    private PaymentTransaction getValidPayment(
            String paymentToken) {

        PaymentTransaction payment =
                paymentRepository
                        .findByPaymentToken(paymentToken)
                        .orElseThrow(() -> {
                            log.warn(
                                    "Payment not found for token: {}",
                                    paymentToken);

                            return new ResourceNotFoundException(
                                    "Payment not found.");
                        });

        if (payment.getPaymentStatus()
                == PaymentStatus.SUCCESS) {

            log.warn(
                    "Attempted to process already completed payment token: {}",
                    paymentToken);

            throw new IllegalStateException(
                    "Payment already completed.");
        }

        if (payment.getTokenExpiry()
                .isBefore(LocalDateTime.now())) {

            log.warn(
                    "Attempted to process expired payment token: {}. Expired at: {}",
                    paymentToken,
                    payment.getTokenExpiry());

            throw new IllegalStateException(
                    "Payment link has expired.");
        }

        return payment;
    }

    /**
     * Retrieves the payment summary associated with a payment token.
     *
     * @param paymentToken the unique payment token
     * @return a {@link PaymentSummaryResponse} containing the payment summary
     *         details
     * @throws ResourceNotFoundException if no payment is found for the token
     */
    @Override
    @Transactional(readOnly = true)
    public PaymentSummaryResponse getPayment(
            String paymentToken) {

        log.debug(
                "Fetching payment summary for token: {}",
                paymentToken);

        PaymentTransaction payment =
                paymentRepository
                        .findByPaymentToken(paymentToken)
                        .orElseThrow(() -> {
                            log.warn(
                                    "Payment not found for token: {}",
                                    paymentToken);

                            return new ResourceNotFoundException(
                                    "Payment not found.");
                        });

        return paymentMapper.toSummary(payment);
    }

    /**
     * Regenerates an expired or new payment link for an application.
     *
     * <p>
     * The existing payment transaction is reused with a newly generated
     * payment token and expiry time. A new payment link is then sent to
     * the citizen through email.
     * </p>
     *
     * @param applicationNumber the unique application reference number
     * @return a {@link PaymentResponse} containing the regenerated payment
     *         link details
     * @throws ResourceNotFoundException if no payment is found for the
     *         application
     * @throws IllegalStateException if the payment has already been completed
     */
    @Override
    public PaymentResponse regeneratePaymentLink(
            String applicationNumber) {

        log.info(
                "Regenerating payment link for application number: {}",
                applicationNumber);

        PaymentTransaction payment =
                paymentRepository
                        .findByApplicationNumber(
                                applicationNumber)
                        .orElseThrow(() -> {
                            log.warn(
                                    "Payment record not found for application number: {}",
                                    applicationNumber);

                            return new ResourceNotFoundException(
                                    "Payment not found.");
                        });

        if (payment.getPaymentStatus()
                == PaymentStatus.SUCCESS) {

            log.warn(
                    "Cannot regenerate payment link. Payment already completed for application: {}",
                    applicationNumber);

            throw new IllegalStateException(
                    "Payment already completed.");
        }

        payment.setPaymentToken(
                "PAY-"
                        + applicationNumber
                        + "-"
                        + (int) (Math.random() * 9000 + 1000));

        payment.setPaymentStatus(
                PaymentStatus.PENDING);

        payment.setTokenExpiry(
                LocalDateTime.now()
                        .plusMinutes(TOKEN_EXPIRY_MINUTES));

        paymentRepository.save(payment);

        log.info(
                "Successfully regenerated payment token for application number: {}",
                applicationNumber);

        try {
            ApplicationSummaryResponse summary =
                    applicationFeignClient
                            .getApplicationSummary(
                                    applicationNumber);

            String citizenEmail =
                    summary.getApplication()
                            .getCitizen()
                            .getEmail();

            String citizenName =
                    summary.getApplication()
                            .getCitizen()
                            .getFullName();

            String newPaymentLink =
                    frontendBaseUrl
                            + "/pay/"
                            + payment.getPaymentToken();

            String emailBody =
                    readTemplate(paymentInitiatedTemplate)
                            .replace(
                                    "{{name}}",
                                    citizenName)
                            .replace(
                                    "{{applicationNumber}}",
                                    applicationNumber)
                            .replace(
                                    "{{processingFee}}",
                                    payment.getProcessingFee()
                                            .toString())
                            .replace(
                                    "{{paymentLink}}",
                                    newPaymentLink)
                            .replace(
                                    "{{regenerateLink}}",
                                    frontendBaseUrl
                                            + "/regenerate/"
                                            + applicationNumber);

            notificationFeignClient.sendEmail(
                    EmailRequest.builder()
                            .to(citizenEmail)
                            .subject(
                                    "IES New Payment Link - "
                                            + applicationNumber)
                            .body(emailBody)
                            .build());

            log.info(
                    "New payment link email sent to citizen for application: {}",
                    applicationNumber);

        } catch (Exception e) {
            log.error(
                    "Failed to send regenerated payment link email for application {}: {}",
                    applicationNumber,
                    e.getMessage(),
                    e);
        }

        return paymentMapper.toResponse(payment);
    }

    /**
     * Retrieves the payment associated with a specific application number.
     *
     * @param applicationNumber the unique application reference number
     * @return a {@link PaymentSummaryResponse} containing the payment summary
     *         details
     * @throws ResourceNotFoundException if no payment is found for the
     *         application
     */
    @Override
    @Transactional(readOnly = true)
    public PaymentSummaryResponse getPaymentByApplicationNumber(
            String applicationNumber) {

        PaymentTransaction payment =
                paymentRepository
                        .findByApplicationNumber(
                                applicationNumber)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Payment not found."));

        return paymentMapper.toSummary(payment);
    }

    /**
     * Sends a payment failure notification email to the citizen.
     *
     * @param payment           the payment transaction entity
     * @param applicationNumber the associated application reference number
     * @param errorMessage      the error message describing the payment failure
     */
    private void sendPaymentFailedEmail(
            PaymentTransaction payment,
            String applicationNumber,
            String errorMessage) {

        try {
            ApplicationSummaryResponse summary =
                    applicationFeignClient
                            .getApplicationSummary(
                                    payment.getApplicationNumber());

            String citizenEmail =
                    summary.getApplication()
                            .getCitizen()
                            .getEmail();

            String citizenName =
                    summary.getApplication()
                            .getCitizen()
                            .getFullName();

            String regenerateLink =
                    frontendBaseUrl
                            + "/regenerate/"
                            + applicationNumber;

            String emailBody =
                    readTemplate(paymentFailedTemplate)
                            .replace(
                                    "{{name}}",
                                    citizenName)
                            .replace(
                                    "{{applicationNumber}}",
                                    payment.getApplicationNumber())
                            .replace(
                                    "{{errorMessage}}",
                                    errorMessage)
                            .replace(
                                    "{{regenerateLink}}",
                                    regenerateLink);

            notificationFeignClient.sendEmail(
                    EmailRequest.builder()
                            .to(citizenEmail)
                            .subject(
                                    "IES Payment Failed - "
                                            + payment.getApplicationNumber())
                            .body(emailBody)
                            .build());

            log.info(
                    "Payment failure email dispatched to citizen: {}",
                    citizenEmail);

        } catch (Exception e) {
            log.error(
                    "Failed to send payment failed email for application {}: {}",
                    payment.getApplicationNumber(),
                    e.getMessage(),
                    e);
        }
    }

    /**
     * Retrieves all payment transactions.
     *
     * <p>
     * This method retrieves all payment transaction records from the database
     * and maps each entity to a {@link PaymentSummaryResponse}.
     * </p>
     *
     * @return a list of {@link PaymentSummaryResponse} objects containing
     *         summary details of all payment transactions
     */
    @Override
    @Transactional(readOnly = true)
    public List<PaymentSummaryResponse> getAllPayments() {

        List<PaymentTransaction> transactions =
                paymentRepository.findAll();

        return transactions.stream()
                .map(paymentMapper::toSummary)
                .collect(Collectors.toList());
    }
}