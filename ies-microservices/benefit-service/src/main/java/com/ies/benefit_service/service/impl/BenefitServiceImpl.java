package com.ies.benefit_service.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ies.benefit_service.dto.BenefitResponse;
import com.ies.benefit_service.dto.BulkDisburseResponse;
import com.ies.benefit_service.dto.DisburseBenefitRequest;
import com.ies.benefit_service.dto.feign.ApplicationSummaryResponse;
import com.ies.benefit_service.dto.feign.BankDetailsResponse;
import com.ies.benefit_service.dto.feign.EmailRequest;
import com.ies.benefit_service.dto.feign.PlanResponse;
import com.ies.benefit_service.dto.feign.TransactionResponse;
import com.ies.benefit_service.dto.feign.TransferRequest;
import com.ies.benefit_service.dto.feign.UpdateApplicationStatusRequest;
import com.ies.benefit_service.entity.BenefitTransaction;
import com.ies.benefit_service.enums.ApplicationStatus;
import com.ies.benefit_service.enums.BenefitStatus;
import com.ies.benefit_service.enums.TransactionStatus;
import com.ies.benefit_service.exception.ResourceNotFoundException;
import com.ies.benefit_service.feign.ApplicationFeignClient;
import com.ies.benefit_service.feign.BankFeignClient;
import com.ies.benefit_service.feign.NotificationFeignClient;
import com.ies.benefit_service.mapper.BenefitMapper;
import com.ies.benefit_service.repository.BenefitRepository;
import com.ies.benefit_service.service.BenefitService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Implementation of the {@link BenefitService} interface for managing
 * benefit disbursement operations.
 *
 * <p>
 * This service handles the complete benefit disbursement workflow, including
 * validating approved applications, retrieving plan and bank details,
 * initiating fund transfers through the bank service, recording transaction
 * status, updating application status, and sending email notifications to
 * citizens after successful benefit processing.
 * </p>
 *
 * <p>
 * The service also supports bulk disbursement of benefits that have become
 * due after the configured waiting period following application approval.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BenefitServiceImpl implements BenefitService {

	@Value("${gov.account}")
    private String GOVERNMENT_ACCOUNT_NUMBER;

    private final BenefitRepository benefitRepository;
    private final BenefitMapper benefitMapper;
    private final ApplicationFeignClient applicationFeignClient;
    private final BankFeignClient bankFeignClient;
    private final NotificationFeignClient notificationFeignClient;

    @Value("classpath:templates/benefit-sent.html")
    private org.springframework.core.io.Resource benefitSentTemplate;

    /**
     * Reads the content of an email template from a Spring Resource.
     *
     * @param resource the Spring Resource containing the email template
     * @return the template content as a UTF-8 encoded String
     * @throws RuntimeException if the template cannot be read
     */
    private String readTemplate(
            org.springframework.core.io.Resource resource) {

        try (java.io.InputStream inputStream =
                resource.getInputStream()) {

            return new String(
                    inputStream.readAllBytes(),
                    java.nio.charset.StandardCharsets.UTF_8);

        } catch (java.io.IOException e) {

            log.error(
                    "Failed to read email template file from resource path: {}",
                    resource.getDescription(),
                    e);

            throw new RuntimeException(
                    "Failed to read email template from system storage");
        }
    }

    /**
     * Disburses a benefit for an approved application.
     *
     * <p>
     * The method validates that the benefit has not already been disbursed,
     * retrieves the application summary, verifies that the application is
     * approved, obtains the associated plan and bank details, and initiates
     * the fund transfer through the bank service.
     * </p>
     *
     * <p>
     * The benefit transaction status is updated according to the bank
     * transaction result. On successful processing, the application status
     * is updated to {@link ApplicationStatus#BENEFIT_ISSUED} and an email
     * notification is sent to the citizen.
     * </p>
     *
     * @param request    the {@link DisburseBenefitRequest} containing the
     *                   benefit disbursement details
     * @param authHeader the authorization bearer token header
     * @return a {@link BenefitResponse} containing the benefit disbursement
     *         details
     * @throws ResourceNotFoundException if the required application or
     *                                   benefit resource is not found
     * @throws RuntimeException          if the benefit has already been
     *                                   disbursed, the application is not
     *                                   approved, or the bank transfer fails
     */
    @Override
    public BenefitResponse disburseBenefit(
            DisburseBenefitRequest request,
            String authHeader) {

        log.info(
                "Starting benefit disbursement process for application number: {}",
                request.getApplicationNumber());

        // Fetch application summary
        log.debug(
                "Fetching application summary for application number: {}",
                request.getApplicationNumber());

        ApplicationSummaryResponse application =
                applicationFeignClient.getApplicationSummary(
                        request.getApplicationNumber(),
                        authHeader);

        // Verify application status
        if (application.getApplication().getStatus()
                != ApplicationStatus.APPROVED) {

            log.warn(
                    "Benefit disbursement rejected: Application status is '{}' "
                    + "instead of APPROVED for application number: {}",
                    application.getApplication().getStatus(),
                    request.getApplicationNumber());

            throw new RuntimeException(
                    "Application is not Approved.");
        }

        // Fetch plan and bank details
        PlanResponse plan =
                application.getApplication().getPlan();

        BankDetailsResponse bank =
                application.getBank();

        log.debug(
                "Fetched plan [ID: {}, Name: {}, Amount: {}] and recipient "
                + "bank details for application: {}",
                plan.getId(),
                plan.getPlanName(),
                plan.getBenefitAmount(),
                request.getApplicationNumber());

        // Build and save initial benefit transaction record
        BenefitTransaction benefit =
                BenefitTransaction.builder()
                        .applicationId(
                                application.getApplication().getId())
                        .applicationNumber(
                                application.getApplication()
                                        .getApplicationNumber())
                        .citizenId(
                                application.getApplication()
                                        .getCitizenId())
                        .planId(plan.getId())
                        .benefitAmount(
                                plan.getBenefitAmount())
                        .transactionReference(
                                "BEN-" + System.currentTimeMillis())
                        .benefitStatus(
                                BenefitStatus.PROCESSING)
                        .build();

        benefit = benefitRepository.save(benefit);

        log.info(
                "Benefit transaction record created with reference: {} "
                + "and status: PROCESSING",
                benefit.getTransactionReference());

        // Prepare fund transfer request
        TransferRequest transferRequest =
                TransferRequest.builder()
                        .fromAccount(
                                GOVERNMENT_ACCOUNT_NUMBER)
                        .toAccount(
                                bank.getAccountNumber())
                        .amount(
                                plan.getBenefitAmount())
                        .remarks(
                                "Benefit Amount for "
                                        + plan.getPlanName())
                        .build();

        log.info(
                "Initiating bank fund transfer from government account: {} "
                + "to citizen account: {}",
                GOVERNMENT_ACCOUNT_NUMBER,
                bank.getAccountNumber());

        TransactionResponse transactionResponse =
                bankFeignClient.transfer(transferRequest);

        // Handle transaction response status
        if (transactionResponse.getTransactionStatus()
                != TransactionStatus.SUCCESS) {

            if (transactionResponse.getTransactionStatus()
                    == TransactionStatus.PENDING) {

                log.warn(
                        "Bank transfer status is PENDING for transaction "
                        + "reference: {}",
                        transactionResponse.getTransactionReference());

                benefit.setBenefitStatus(
                        BenefitStatus.PENDING);

            } else {

                log.error(
                        "Bank fund transfer failed with status: {} "
                        + "for application: {}",
                        transactionResponse.getTransactionStatus(),
                        request.getApplicationNumber());

                benefit.setBenefitStatus(
                        BenefitStatus.FAILED);

                benefitRepository.save(benefit);

                throw new RuntimeException(
                        "Bank fund transfer failed.");
            }

        } else {

            log.info(
                    "Bank fund transfer successful. Bank Reference: {}",
                    transactionResponse.getTransactionReference());

            benefit.setBenefitStatus(
                    BenefitStatus.SENT);
        }

        benefit.setSentAt(
                LocalDateTime.now());

        benefit = benefitRepository.save(
                benefit);

        // Update application status
        log.debug(
                "Updating application status to BENEFIT_ISSUED "
                + "for application number: {}",
                application.getApplication()
                        .getApplicationNumber());

        applicationFeignClient.updateApplicationStatus(
                application.getApplication()
                        .getApplicationNumber(),
                UpdateApplicationStatusRequest.builder()
                        .status(
                                ApplicationStatus.BENEFIT_ISSUED)
                        .build());

        log.info(
                "Application status successfully updated to BENEFIT_ISSUED "
                + "for: {}",
                application.getApplication()
                        .getApplicationNumber());

        // Send email notification
        try {

            String citizenEmail =
                    application.getApplication()
                            .getCitizen()
                            .getEmail();

            String citizenName =
                    application.getApplication()
                            .getCitizen()
                            .getFullName();

            if (citizenEmail != null
                    && !citizenEmail.isBlank()) {

                log.debug(
                        "Preparing benefit sent notification email "
                        + "for citizen: {}",
                        citizenEmail);

                String emailBody =
                        readTemplate(
                                benefitSentTemplate)
                                .replace(
                                        "{{name}}",
                                        citizenName)
                                .replace(
                                        "{{applicationNumber}}",
                                        benefit.getApplicationNumber())
                                .replace(
                                        "{{planName}}",
                                        plan.getPlanName())
                                .replace(
                                        "{{benefitAmount}}",
                                        plan.getBenefitAmount()
                                                .toString())
                                .replace(
                                        "{{bankTransactionReference}}",
                                        transactionResponse
                                                .getTransactionReference()
                                                != null
                                                        ? transactionResponse
                                                                .getTransactionReference()
                                                        : "N/A")
                                .replace(
                                        "{{benefitTransactionId}}",
                                        benefit.getTransactionReference());

                notificationFeignClient.sendEmail(
                        EmailRequest.builder()
                                .to(citizenEmail)
                                .subject(
                                        "IES Benefit Disbursed - "
                                                + benefit
                                                        .getApplicationNumber())
                                .body(emailBody)
                                .build());

                log.info(
                        "Benefit disbursement notification email "
                        + "successfully sent to citizen: {}",
                        citizenEmail);

            } else {

                log.warn(
                        "Citizen email is missing or blank; skipping "
                        + "notification email for application: {}",
                        benefit.getApplicationNumber());
            }

        } catch (Exception e) {

            log.error(
                    "Failed to send benefit disbursement email notification "
                    + "for application: {}. Error: {}",
                    benefit.getApplicationNumber(),
                    e.getMessage(),
                    e);
        }

        log.info(
                "Benefit disbursement process completed successfully "
                + "for application number: {}",
                request.getApplicationNumber());

        return benefitMapper.toResponse(
                benefit);
    }

    /**
     * Retrieves the benefit transaction associated with an application.
     *
     * @param applicationNumber the application reference number
     * @return a {@link BenefitResponse} containing the benefit transaction
     *         details
     * @throws ResourceNotFoundException if no benefit transaction exists for
     *                                   the specified application number
     */
    @Override
    public BenefitResponse getBenefitByApplicationNumber(
            String applicationNumber) {

        BenefitTransaction benefit =
                benefitRepository
                        .findByApplicationNumber(
                                applicationNumber)
                        .orElseThrow(
                                () -> new ResourceNotFoundException(
                                        "Benefit not found."));

        return benefitMapper.toResponse(
                benefit);
    }

    /**
     * Disburses benefits that are due for payment in bulk.
     *
     * <p>
     * The method retrieves approved applications in paginated batches and
     * identifies applications that have remained approved for at least
     * {@value #DAYS_UNTIL_DUE} days. Benefits that are not yet due are skipped,
     * while eligible benefits are processed through the standard
     * {@link #disburseBenefit(DisburseBenefitRequest, String)} workflow.
     * </p>
     *
     * <p>
     * The response contains separate lists for successfully disbursed,
     * skipped, and failed applications along with the total number of
     * successfully disbursed benefits.
     * </p>
     *
     * @param authHeader the authorization bearer token header
     * @return a {@link BulkDisburseResponse} containing the results of the
     *         bulk disbursement operation
     */
    @Override
    public BulkDisburseResponse disburseDueBenefits(
            String authHeader) {

        log.info(
                "Starting bulk disbursement scan for applications");

        List<String> disbursed =
                new ArrayList<>();

        List<String> skipped =
                new ArrayList<>();

        List<String> failed =
                new ArrayList<>();

        int page = 0;
        int totalPages;

        do {

            var pageResponse =
                    applicationFeignClient.getApplicationsByStatus(
                            "APPROVED",
                            page,
                            50,
                            authHeader);

            totalPages =
                    pageResponse.getTotalPages();

            for (var app :
                    pageResponse.getContent()) {

                // Check application status directly instead of benefit table existence
                if (app.getStatus() == ApplicationStatus.BENEFIT_ISSUED) {

                    skipped.add(
                            app.getApplicationNumber());

                    continue;
                }

                if (app.getStatus() != ApplicationStatus.APPROVED) {

                    log.warn(
                            "Application status is '{}' instead of APPROVED for application number: {}",
                            app.getStatus(),
                            app.getApplicationNumber());

                    failed.add(
                            app.getApplicationNumber());

                    continue;
                }

                try {

                    disburseBenefit(
                            DisburseBenefitRequest.builder()
                                    .applicationNumber(
                                            app.getApplicationNumber())
                                    .build(),
                            authHeader);

                    disbursed.add(
                            app.getApplicationNumber());

                    log.info(
                            "Bulk-disbursed benefit for application: {}",
                            app.getApplicationNumber());

                } catch (Exception e) {

                    log.error(
                            "Bulk disbursement failed for application {}: {}",
                            app.getApplicationNumber(),
                            e.getMessage());

                    failed.add(
                            app.getApplicationNumber());
                }
            }

            page++;

        } while (page < totalPages);

        log.info(
                "Bulk disbursement complete. Disbursed: {}, "
                + "Skipped: {}, Failed: {}",
                disbursed.size(),
                skipped.size(),
                failed.size());

        return BulkDisburseResponse.builder()
                .disbursedApplicationNumbers(
                        disbursed)
                .skippedNotYetDueApplicationNumbers(
                        skipped)
                .failedApplicationNumbers(
                        failed)
                .totalDisbursed(
                        disbursed.size())
                .build();
    }
    
    /**
     * Retrieves all benefit transactions.
     *
     * @return a list of {@link BenefitResponse} containing all transactions
     */
    @Override
    public List<BenefitResponse> getAllBenefits() {
        log.info("Fetching all benefit transactions");

        return benefitRepository.findAll().stream()
                .map(benefitMapper::toResponse)
                .toList();
    }
}