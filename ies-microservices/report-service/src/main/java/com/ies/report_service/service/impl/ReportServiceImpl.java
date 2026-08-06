package com.ies.report_service.service.impl;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.ies.report_service.dto.ReportFilterRequest;
import com.ies.report_service.dto.ReportResponse;
import com.ies.report_service.dto.ReportRowResponse;
import com.ies.report_service.dto.feign.ApiResponse;
import com.ies.report_service.dto.feign.ApplicationResponse;
import com.ies.report_service.dto.feign.BenefitResponse;
import com.ies.report_service.dto.feign.EligibilityResponse;
import com.ies.report_service.dto.feign.PageResponse;
import com.ies.report_service.dto.feign.PaymentSummaryResponse;
import com.ies.report_service.dto.feign.PlanResponse;
import com.ies.report_service.enums.ApplicationStatus;
import com.ies.report_service.feign.ApplicationFeignClient;
import com.ies.report_service.feign.BenefitFeignClient;
import com.ies.report_service.feign.EligibilityFeignClient;
import com.ies.report_service.feign.PaymentFeignClient;
import com.ies.report_service.feign.PlanFeignClient;
import com.ies.report_service.service.ReportService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Implementation of the {@link ReportService} interface.
 * <p>
 * Provides functionality for filtering applications and generating reports
 * with optional eligibility, payment, and benefit information.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    /**
     * Feign client used to retrieve application information.
     */
    private final ApplicationFeignClient applicationFeignClient;

    /**
     * Feign client used to retrieve plan information.
     */
    private final PlanFeignClient planFeignClient;

    /**
     * Feign client used to retrieve eligibility information.
     */
    private final EligibilityFeignClient eligibilityFeignClient;

    /**
     * Feign client used to retrieve payment information.
     */
    private final PaymentFeignClient paymentFeignClient;

    /**
     * Feign client used to retrieve benefit information.
     */
    private final BenefitFeignClient benefitFeignClient;

    /**
     * Application statuses considered part of the approved status group.
     */
    private static final Set<ApplicationStatus> APPROVED_GROUP = Set.of(
            ApplicationStatus.APPROVED,
            ApplicationStatus.BENEFIT_ISSUED
    );

    /**
     * Application statuses considered part of the rejected status group.
     */
    private static final Set<ApplicationStatus> REJECTED_GROUP = Set.of(
            ApplicationStatus.REJECTED
    );

    /**
     * Application statuses considered part of the pending status group.
     */
    private static final Set<ApplicationStatus> PENDING_GROUP = Set.of(
            ApplicationStatus.DRAFT,
            ApplicationStatus.SUBMITTED,
            ApplicationStatus.UNDER_REVIEW,
            ApplicationStatus.ELIGIBILITY_CHECK,
            ApplicationStatus.PAYMENT_PROCESSING,
            ApplicationStatus.PAYMENT_DONE
    );

    /**
     * Retrieves all plans available from the plan-service.
     *
     * @return list of available plans
     */
    @Override
    public List<PlanResponse> getAllPlans() {
        return planFeignClient.getAllPlans();
    }

    /**
     * Generates a report by retrieving applications, applying the requested
     * filters, and enriching the resulting records with additional data
     * based on the requested report scope.
     *
     * @param filter report filtering criteria
     * @return generated report containing filtered application records
     */
    @Override
    public ReportResponse generateReport(ReportFilterRequest filter) {
        log.info("Generating report with filter: {}", filter);

        PageResponse<ApplicationResponse> page =
                applicationFeignClient.getAllApplications(0, 1000);

        List<ApplicationResponse> applications = page.getContent();

        LocalDateTime from = filter.getFromDate() != null
                ? filter.getFromDate().atStartOfDay()
                : null;

        LocalDateTime to = filter.getToDate() != null
                ? filter.getToDate().atTime(LocalTime.MAX)
                : null;

        List<ApplicationResponse> filteredApplications = applications.stream()
                .filter(app -> matchesCitizenSearch(
                        app,
                        filter.getCitizenSearch()))
                .filter(app -> matchesAppliedBy(
                        app,
                        filter.getAppliedBy()))
                .filter(app -> matchesStatusGroup(
                        app,
                        filter.getStatusGroup()))
                .filter(app -> filter.getPlanId() == null
                        || filter.getPlanId().equals(app.getPlanId()))
                .filter(app -> matchesDateRange(app, from, to))
                .collect(Collectors.toList());

        log.info(
                "Filtered down to {} applications out of {}",
                filteredApplications.size(),
                applications.size()
        );

        String scope = filter.getScope() == null
                ? "SUMMARY"
                : filter.getScope();

        List<ReportRowResponse> rows = filteredApplications.stream()
                .map(app -> buildRow(app, scope))
                .collect(Collectors.toList());

        return ReportResponse.builder()
                .rows(rows)
                .totalCount(rows.size())
                .build();
    }

    /**
     * Determines whether an application matches the provided citizen search
     * value.
     * <p>
     * The search is performed against the citizen's full name,
     * citizen number, or citizen ID.
     * </p>
     *
     * @param app application to evaluate
     * @param search citizen search value
     * @return {@code true} if the application matches the search criteria;
     *         {@code false} otherwise
     */
    private boolean matchesCitizenSearch(
            ApplicationResponse app,
            String search) {

        if (search == null || search.isBlank()) {
            return true;
        }

        if (app.getCitizen() == null) {
            return false;
        }

        String query = search.trim().toLowerCase();

        String name = app.getCitizen().getFullName() != null
                ? app.getCitizen().getFullName().toLowerCase()
                : "";

        String number = app.getCitizen().getCitizenNumber() != null
                ? app.getCitizen().getCitizenNumber().toLowerCase()
                : "";

        String id = app.getCitizenId() != null
                ? app.getCitizenId().toString()
                : "";

        return name.contains(query)
                || number.contains(query)
                || id.equals(query);
    }

    /**
     * Determines whether an application matches the specified applicant type.
     *
     * @param app application to evaluate
     * @param appliedBy applicant type filter
     * @return {@code true} if the application matches the applicant type;
     *         {@code false} otherwise
     */
    private boolean matchesAppliedBy(
            ApplicationResponse app,
            String appliedBy) {

        if (appliedBy == null || "ALL".equalsIgnoreCase(appliedBy)) {
            return true;
        }

        if (app.getSource() == null) {
            return false;
        }

        return app.getSource().name().equalsIgnoreCase(appliedBy)
                || (appliedBy.equalsIgnoreCase("CASE_WORKER")
                && app.getSource().name().equals("WORKER"));
    }

    /**
     * Determines whether an application belongs to the requested
     * grouped status category.
     *
     * @param app application to evaluate
     * @param statusGroup grouped status filter
     * @return {@code true} if the application belongs to the requested group;
     *         {@code false} otherwise
     */
    private boolean matchesStatusGroup(
            ApplicationResponse app,
            String statusGroup) {

        if (statusGroup == null || "ALL".equalsIgnoreCase(statusGroup)) {
            return true;
        }

        ApplicationStatus status = app.getStatus();

        return switch (statusGroup.toUpperCase()) {
            case "APPROVED" -> APPROVED_GROUP.contains(status);
            case "REJECTED" -> REJECTED_GROUP.contains(status);
            case "PENDING" -> PENDING_GROUP.contains(status);
            default -> true;
        };
    }

    /**
     * Determines whether an application was created within the specified
     * date and time range.
     *
     * @param app application to evaluate
     * @param from start of the date range, inclusive
     * @param to end of the date range, inclusive
     * @return {@code true} if the application falls within the date range;
     *         {@code false} otherwise
     */
    private boolean matchesDateRange(
            ApplicationResponse app,
            LocalDateTime from,
            LocalDateTime to) {

        if (from == null && to == null) {
            return true;
        }

        if (app.getCreatedAt() == null) {
            return false;
        }

        if (from != null && app.getCreatedAt().isBefore(from)) {
            return false;
        }

        if (to != null && app.getCreatedAt().isAfter(to)) {
            return false;
        }

        return true;
    }

    /**
     * Builds a report row containing core application information and,
     * depending on the requested scope, additional eligibility, payment,
     * and benefit information.
     *
     * @param app application from which the report row is created
     * @param scope requested report scope
     * @return populated report row
     */
    private ReportRowResponse buildRow(
            ApplicationResponse app,
            String scope) {

        ReportRowResponse.ReportRowResponseBuilder row =
                ReportRowResponse.builder()
                        .id(app.getId())
                        .applicationNumber(app.getApplicationNumber())
                        .citizenName(app.getCitizen() != null
                                ? app.getCitizen().getFullName()
                                : null)
                        .citizenNumber(app.getCitizen() != null
                                ? app.getCitizen().getCitizenNumber()
                                : null)
                        .planName(app.getPlan() != null
                                ? app.getPlan().getPlanName()
                                : null)
                        .source(app.getSource() != null
                                ? app.getSource().name()
                                : null)
                        .status(app.getStatus() != null
                                ? app.getStatus().name()
                                : null)
                        .appliedOn(app.getCreatedAt())
                        .submittedAt(app.getUpdatedAt());

        boolean includeEligibility =
                "ELIGIBILITY".equals(scope)
                        || "FULL".equals(scope);

        boolean includePayment =
                "PAYMENT".equals(scope)
                        || "FULL".equals(scope);

        boolean includeBenefit =
                "BENEFIT".equals(scope)
                        || "FULL".equals(scope);

        if (includeEligibility) {
            populateEligibilityDetails(app, row);
        }

        if (includePayment) {
            populatePaymentDetails(app, row);
        }

        if (includeBenefit) {
            populateBenefitDetails(app, row);
        }

        return row.build();
    }

    /**
     * Retrieves and populates eligibility information for an application.
     *
     * @param app application whose eligibility information is required
     * @param row report row builder to populate
     */
    private void populateEligibilityDetails(
            ApplicationResponse app,
            ReportRowResponse.ReportRowResponseBuilder row) {

        try {
            EligibilityResponse eligibility =
                    eligibilityFeignClient.getByApplicationNumber(
                            app.getApplicationNumber());

            row.eligibilityStatus(
                            eligibility.getStatus() != null
                                    ? eligibility.getStatus().name()
                                    : null)
                    .eligibilityBenefitAmount(
                            eligibility.getBenefitAmount())
                    .eligibilityDenialReason(
                            eligibility.getDenialReason());

        } catch (Exception ex) {
            log.debug(
                    "No eligibility result for application {}",
                    app.getApplicationNumber()
            );
        }
    }

    /**
     * Retrieves and populates payment information for an application.
     *
     * @param app application whose payment information is required
     * @param row report row builder to populate
     */
    private void populatePaymentDetails(
            ApplicationResponse app,
            ReportRowResponse.ReportRowResponseBuilder row) {

        try {
            ApiResponse<PaymentSummaryResponse> response =
                    paymentFeignClient.getByApplicationNumber(
                            app.getApplicationNumber());

            PaymentSummaryResponse payment = response.getData();

            row.paymentStatus(
                            payment.getPaymentStatus() != null
                                    ? payment.getPaymentStatus().name()
                                    : null)
                    .paymentMethod(
                            payment.getPaymentMethod() != null
                                    ? payment.getPaymentMethod().name()
                                    : null)
                    .paymentReference(
                            payment.getPaymentReference())
                    .bankTransactionReference(
                            payment.getBankTransactionReference())
                    .processingFee(
                            payment.getProcessingFee())
                    .paidAt(
                            payment.getPaidAt());

        } catch (Exception ex) {
            log.debug(
                    "No payment record for application {}",
                    app.getApplicationNumber()
            );
        }
    }

    /**
     * Retrieves and populates benefit information for an application.
     *
     * @param app application whose benefit information is required
     * @param row report row builder to populate
     */
    private void populateBenefitDetails(
            ApplicationResponse app,
            ReportRowResponse.ReportRowResponseBuilder row) {

        try {
            BenefitResponse benefit =
                    benefitFeignClient.getByApplicationNumber(
                            app.getApplicationNumber());

            row.benefitStatus(
                            benefit.getBenefitStatus() != null
                                    ? benefit.getBenefitStatus().name()
                                    : null)
                    .benefitAmount(
                            benefit.getBenefitAmount())
                    .benefitTransactionReference(
                            benefit.getTransactionReference())
                    .benefitSentAt(
                            benefit.getSentAt());

        } catch (Exception ex) {
            log.debug(
                    "No benefit record for application {}",
                    app.getApplicationNumber()
            );
        }
    }
}