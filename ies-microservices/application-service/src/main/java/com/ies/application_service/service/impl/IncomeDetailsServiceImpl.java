package com.ies.application_service.service.impl;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.ies.application_service.dto.feign.CitizenResponse;
import com.ies.application_service.dto.request.IncomeDetailsRequest;
import com.ies.application_service.dto.response.IncomeDetailsResponse;
import com.ies.application_service.entity.Application;
import com.ies.application_service.entity.IncomeDetails;
import com.ies.application_service.enums.ApplicationStatus;
import com.ies.application_service.exceptions.BadRequestException;
import com.ies.application_service.exceptions.ResourceNotFoundException;
import com.ies.application_service.feign.CitizenFeignClient;
import com.ies.application_service.helper.ApplicationAuthorizationHelper;
import com.ies.application_service.mapper.IncomeDetailsMapper;
import com.ies.application_service.repository.ApplicationRepository;
import com.ies.application_service.repository.IncomeDetailsRepository;
import com.ies.application_service.security.JwtService;
import com.ies.application_service.service.IncomeDetailsService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Implementation of the {@link IncomeDetailsService} interface for managing
 * income details associated with applications.
 *
 * <p>
 * This service handles adding, retrieving, and updating income details
 * for applications. It also calculates the total monthly income based on
 * the different income sources provided by the applicant. Access validation
 * ensures that citizens can modify only their own applications and that
 * income details can only be modified while the application is in
 * {@link ApplicationStatus#DRAFT} status.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IncomeDetailsServiceImpl implements IncomeDetailsService {

    private final IncomeDetailsRepository incomeRepository;
    private final ApplicationRepository applicationRepository;
    private final IncomeDetailsMapper incomeMapper;
    private final JwtService jwtService;
    private final CitizenFeignClient citizenFeignClient;
    private final ApplicationAuthorizationHelper authorizationHelper;

    /**
     * Adds income details to an application.
     *
     * <p>
     * The method validates that the application exists, verifies that the
     * authenticated user has access to modify the application, and ensures
     * that income details have not already been added. The total monthly
     * income is calculated from all available income sources before the
     * details are persisted.
     * </p>
     *
     * @param applicationNumber the application reference number
     * @param request           the request containing the income details
     * @param token             the security token of the authenticated user
     * @return the newly created income details response
     * @throws ResourceNotFoundException if the application does not exist
     * @throws BadRequestException       if income details already exist or
     *                                   the application cannot be modified
     */
    @Override
    public IncomeDetailsResponse addIncomeDetails(
            String applicationNumber,
            IncomeDetailsRequest request,
            String token) {

        log.info(
                "Adding income details for application number: {}",
                applicationNumber);

        Application application =
                getApplication(applicationNumber);

        validateAccess(application, token);

        if (incomeRepository.existsByApplicationId(application.getId())) {

            log.warn(
                    "Income details already exist for application ID: {}",
                    application.getId());

            throw new BadRequestException(
                    "Income details already exist.");
        }

        IncomeDetails income = IncomeDetails.builder()
                .applicationId(application.getId())
                .employmentStatus(request.getEmploymentStatus())
                .monthlySalaryIncome(request.getMonthlySalaryIncome())
                .monthlyBusinessIncome(request.getMonthlyBusinessIncome())
                .monthlyPropertyIncome(request.getMonthlyPropertyIncome())
                .monthlyOtherIncome(request.getMonthlyOtherIncome())
                .totalMonthlyIncome(calculateTotal(request))
                .build();

        incomeRepository.save(income);

        log.info(
                "Successfully added income details for application number: {}",
                applicationNumber);

        return incomeMapper.toResponse(income);
    }

    /**
     * Retrieves the income details associated with an application.
     *
     * <p>
     * The method validates the existence of the application and ensures
     * that the authenticated user has permission to access the application.
     * </p>
     *
     * @param applicationNumber the application reference number
     * @param token             the security token of the authenticated user
     * @return the income details response
     * @throws ResourceNotFoundException if the application or income details
     *                                   do not exist
     * @throws BadRequestException       if the authenticated user does not have
     *                                   access to the application
     */
    @Override
    public IncomeDetailsResponse getIncomeDetails(
            String applicationNumber,
            String token) {

        log.info(
                "Fetching income details for application number: {}",
                applicationNumber);

        Application application =
                getApplication(applicationNumber);

        validateAccess(application, token);

        IncomeDetails income = incomeRepository
                .findByApplicationId(application.getId())
                .orElseThrow(() -> {

                    log.warn(
                            "Income details not found for application number: {}",
                            applicationNumber);

                    return new ResourceNotFoundException(
                            "Income details not found.");
                });

        return incomeMapper.toResponse(income);
    }

    /**
     * Updates the income details associated with an application.
     *
     * <p>
     * The method validates the application and authenticated user's access
     * before updating the existing income details. The total monthly income
     * is recalculated using the updated income values. The application must
     * be in {@link ApplicationStatus#DRAFT} status to allow modification.
     * </p>
     *
     * @param applicationNumber the application reference number
     * @param request           the request containing the updated income details
     * @param token             the security token of the authenticated user
     * @return the updated income details response
     * @throws ResourceNotFoundException if the application or income details
     *                                   do not exist
     * @throws BadRequestException       if the application cannot be modified
     *                                   by the authenticated user
     */
    @Override
    public IncomeDetailsResponse updateIncomeDetails(
            String applicationNumber,
            IncomeDetailsRequest request,
            String token) {

        log.info(
                "Updating income details for application number: {}",
                applicationNumber);

        Application application =
                getApplication(applicationNumber);

        validateAccess(application, token);

        IncomeDetails income = incomeRepository
                .findByApplicationId(application.getId())
                .orElseThrow(() -> {

                    log.warn(
                            "Income details not found for update with application number: {}",
                            applicationNumber);

                    return new ResourceNotFoundException(
                            "Income details not found.");
                });

        income.setEmploymentStatus(
                request.getEmploymentStatus());

        income.setMonthlySalaryIncome(
                request.getMonthlySalaryIncome());

        income.setMonthlyBusinessIncome(
                request.getMonthlyBusinessIncome());

        income.setMonthlyPropertyIncome(
                request.getMonthlyPropertyIncome());

        income.setMonthlyOtherIncome(
                request.getMonthlyOtherIncome());

        income.setTotalMonthlyIncome(
                calculateTotal(request));

        incomeRepository.save(income);

        log.info(
                "Successfully updated income details for application number: {}",
                applicationNumber);

        return incomeMapper.toResponse(income);
    }

    /**
     * Retrieves an application using its application number.
     *
     * @param applicationNumber the application reference number
     * @return the application entity
     * @throws ResourceNotFoundException if no application exists with the
     *                                   specified application number
     */
    private Application getApplication(
            String applicationNumber) {

        return applicationRepository
                .findByApplicationNumber(applicationNumber)
                .orElseThrow(() -> {

                    log.warn(
                            "Application not found with number: {}",
                            applicationNumber);

                    return new ResourceNotFoundException(
                            "Application not found.");
                });
    }

    /**
     * Validates whether the authenticated user has permission to access or
     * modify the specified application.
     *
     * <p>
     * For users with the CITIZEN role, the method verifies that the application
     * belongs to the authenticated citizen. It also ensures that the
     * application is currently in {@link ApplicationStatus#DRAFT} status.
     * </p>
     *
     * @param application the application to validate
     * @param token       the security token of the authenticated user
     * @throws BadRequestException if the application is not in draft status
     *                             and therefore cannot be modified
     */
    private void validateAccess(
            Application application,
            String token) {

        String role = jwtService.extractRole(token);

        if ("CITIZEN".equals(role)) {

            CitizenResponse citizen =
                    citizenFeignClient.getCitizenByUserId(
                            jwtService.extractUserId(token));

            authorizationHelper.validateCitizenOwnership(
                    application,
                    citizen);
        }

        if (application.getStatus() != ApplicationStatus.DRAFT) {

            log.warn(
                    "Validation failed: Application status is not DRAFT for application ID: {}",
                    application.getId());

            throw new BadRequestException(
                    "Only draft applications can be modified.");
        }
    }

    /**
     * Calculates the total monthly income from all income sources provided
     * in the income details request.
     *
     * <p>
     * The total is calculated by adding monthly salary income, business
     * income, property income, and other income.
     * </p>
     *
     * @param request the income details request containing individual income values
     * @return the calculated total monthly income
     */
    private BigDecimal calculateTotal(
            IncomeDetailsRequest request) {

        return request.getMonthlySalaryIncome()
                .add(request.getMonthlyBusinessIncome())
                .add(request.getMonthlyPropertyIncome())
                .add(request.getMonthlyOtherIncome());
    }
}