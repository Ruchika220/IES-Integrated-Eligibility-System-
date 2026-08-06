package com.ies.benefit_service.scheduler;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.ies.benefit_service.dto.feign.ApplicationResponse;
import com.ies.benefit_service.dto.feign.PageResponse;
import com.ies.benefit_service.dto.feign.UpdateApplicationStatusRequest;
import com.ies.benefit_service.entity.BenefitTransaction;
import com.ies.benefit_service.enums.ApplicationStatus;
import com.ies.benefit_service.enums.PlanFrequency;
import com.ies.benefit_service.feign.ApplicationFeignClient;
import com.ies.benefit_service.repository.BenefitRepository;
import com.ies.benefit_service.security.JwtService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Scheduled job that renews recurring monthly benefits.
 *
 * <p>
 * Applications whose benefit has been issued (status
 * {@link ApplicationStatus#BENEFIT_ISSUED}) are periodically scanned. For any
 * such application whose associated plan has a {@link PlanFrequency#MONTHLY}
 * frequency, and for which at least one calendar month has elapsed since the
 * last benefit was sent, the application status is reverted to
 * {@link ApplicationStatus#APPROVED}. This makes the application eligible
 * again for the next disbursement cycle (see
 * {@code BenefitServiceImpl#disburseDueBenefits}).
 * </p>
 *
 * <p>
 * Because this job runs on a timer rather than in response to an incoming
 * HTTP request, there is no user-supplied Authorization header available to
 * forward to the application-service. A short-lived, internally signed
 * service token is generated for each run instead (see
 * {@link JwtService#generateServiceToken(long)}).
 * </p>
 *
 * <p>
 * <b>Known limitation:</b> {@code BenefitTransaction.applicationNumber} is
 * currently a unique column, and {@code disburseBenefit(...)} rejects any
 * application number that already has a transaction row. That means once
 * this job re-approves an application, the next disbursement attempt for it
 * will fail with "Benefit already disbursed for this application" rather
 * than recording a fresh monthly payment. Supporting true recurring payouts
 * requires either dropping that uniqueness constraint (and instead guarding
 * against duplicate disbursement within the same monthly cycle) or moving to
 * a transaction-per-period model. That change is out of scope here and
 * should be addressed before relying on this job to drive multi-month
 * disbursement cycles end-to-end.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BenefitRenewalScheduler {

    /** Page size used when paging through BENEFIT_ISSUED applications. */
    private static final int PAGE_SIZE = 50;

    /** Validity window, in milliseconds, for the internally generated service token. */
    private static final long SERVICE_TOKEN_VALIDITY_MILLIS = 15L * 60 * 1000;

    private final ApplicationFeignClient applicationFeignClient;
    private final BenefitRepository benefitRepository;
    private final JwtService jwtService;

    /**
     * Scans BENEFIT_ISSUED applications and reverts any monthly-plan
     * application to APPROVED once a month has elapsed since its benefit was
     * last sent.
     *
     * <p>
     * Runs on the schedule configured via {@code benefit.renewal.cron}.
     * </p>
     */
    @Scheduled(cron = "${benefit.renewal.cron:0 0 1 * * *}")
    public void renewMonthlyBenefits() {

        log.info(
                "Starting monthly benefit renewal scan for applications "
                + "in BENEFIT_ISSUED status");

        String authHeader =
                "Bearer " + jwtService.generateServiceToken(
                        SERVICE_TOKEN_VALIDITY_MILLIS);

        List<String> renewed = new ArrayList<>();
        List<String> skippedNotDue = new ArrayList<>();
        List<String> skippedNotMonthly = new ArrayList<>();
        List<String> skippedNoBenefitRecord = new ArrayList<>();

        int page = 0;
        int totalPages;

        do {

            PageResponse<ApplicationResponse> pageResponse =
                    applicationFeignClient.getApplicationsByStatus(
                            ApplicationStatus.BENEFIT_ISSUED.name(),
                            page,
                            PAGE_SIZE,
                            authHeader);

            totalPages = pageResponse.getTotalPages();

            for (ApplicationResponse app : pageResponse.getContent()) {

                PlanFrequency frequency =
                        app.getPlan() != null
                                ? app.getPlan().getFrequency()
                                : null;

                if (frequency != PlanFrequency.MONTHLY) {

                    skippedNotMonthly.add(app.getApplicationNumber());
                    continue;
                }

                Optional<BenefitTransaction> benefit =
                        benefitRepository.findByApplicationNumber(
                                app.getApplicationNumber());

                if (benefit.isEmpty()
                        || benefit.get().getSentAt() == null) {

                    log.warn(
                            "Application {} is BENEFIT_ISSUED but has no "
                            + "benefit transaction with a sentAt timestamp; "
                            + "skipping renewal check",
                            app.getApplicationNumber());

                    skippedNoBenefitRecord.add(app.getApplicationNumber());
                    continue;
                }

                LocalDateTime nextDueDate =
                        benefit.get().getSentAt().plusMonths(1);

                if (nextDueDate.isAfter(LocalDateTime.now())) {

                    skippedNotDue.add(app.getApplicationNumber());
                    continue;
                }

                applicationFeignClient.updateApplicationStatus(
                        app.getApplicationNumber(),
                        UpdateApplicationStatusRequest.builder()
                                .status(ApplicationStatus.APPROVED)
                                .build());

                log.info(
                        "Renewed monthly benefit application {}: status "
                        + "reverted from BENEFIT_ISSUED to APPROVED "
                        + "(last sent at {})",
                        app.getApplicationNumber(),
                        benefit.get().getSentAt());

                renewed.add(app.getApplicationNumber());
            }

            page++;

        } while (page < totalPages);

        log.info(
                "Monthly benefit renewal scan complete. Renewed: {}, "
                + "Not yet due: {}, Not monthly: {}, No benefit record: {}",
                renewed.size(),
                skippedNotDue.size(),
                skippedNotMonthly.size(),
                skippedNoBenefitRecord.size());
    }
}