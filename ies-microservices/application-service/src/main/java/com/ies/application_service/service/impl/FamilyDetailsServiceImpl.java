package com.ies.application_service.service.impl;

import org.springframework.stereotype.Service;

import com.ies.application_service.dto.feign.CitizenResponse;
import com.ies.application_service.dto.request.FamilyDetailsRequest;
import com.ies.application_service.dto.response.FamilyDetailsResponse;
import com.ies.application_service.entity.Application;
import com.ies.application_service.entity.FamilyDetails;
import com.ies.application_service.enums.ApplicationStatus;
import com.ies.application_service.exceptions.BadRequestException;
import com.ies.application_service.exceptions.ResourceNotFoundException;
import com.ies.application_service.feign.CitizenFeignClient;
import com.ies.application_service.helper.ApplicationAuthorizationHelper;
import com.ies.application_service.mapper.FamilyDetailsMapper;
import com.ies.application_service.repository.ApplicationRepository;
import com.ies.application_service.repository.FamilyDetailsRepository;
import com.ies.application_service.security.JwtService;
import com.ies.application_service.service.FamilyDetailsService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Implementation of the {@link FamilyDetailsService} interface for managing
 * family details associated with applications.
 *
 * <p>
 * This service handles adding, retrieving, and updating family details
 * for applications. It also validates application ownership and ensures
 * that family details can only be modified while the application is in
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
public class FamilyDetailsServiceImpl implements FamilyDetailsService {

    private final FamilyDetailsRepository familyRepository;
    private final ApplicationRepository applicationRepository;
    private final FamilyDetailsMapper familyMapper;
    private final JwtService jwtService;
    private final CitizenFeignClient citizenFeignClient;
    private final ApplicationAuthorizationHelper authorizationHelper;

    /**
     * Adds family details to an application.
     *
     * <p>
     * The method validates that the application exists, verifies that the
     * authenticated user has access to modify the application, and ensures
     * that family details have not already been added.
     * </p>
     *
     * @param applicationNumber the application reference number
     * @param request           the request containing the family details
     * @param token             the security token of the authenticated user
     * @return the newly created family details response
     * @throws ResourceNotFoundException if the application does not exist
     * @throws BadRequestException       if family details already exist or
     *                                   the application cannot be modified
     */
    @Override
    public FamilyDetailsResponse addFamilyDetails(
            String applicationNumber,
            FamilyDetailsRequest request,
            String token) {

        log.info(
                "Adding family details for application number: {}",
                applicationNumber);

        Application application =
                getApplication(applicationNumber);

        validateAccess(application, token);

        if (familyRepository.existsByApplicationId(application.getId())) {

            log.warn(
                    "Family details already exist for application ID: {}",
                    application.getId());

            throw new BadRequestException(
                    "Family details already exist.");
        }

        FamilyDetails family = FamilyDetails.builder()
                .applicationId(application.getId())
                .maritalStatus(request.getMaritalStatus())
                .spouseName(request.getSpouseName())
                .numberOfChildren(request.getNumberOfChildren())
                .familyMembers(request.getFamilyMembers())
                .build();

        familyRepository.save(family);

        log.info(
                "Successfully added family details for application number: {}",
                applicationNumber);

        return familyMapper.toResponse(family);
    }

    /**
     * Retrieves the family details associated with an application.
     *
     * <p>
     * The method validates the existence of the application and ensures
     * that the authenticated user has permission to access the application.
     * </p>
     *
     * @param applicationNumber the application reference number
     * @param token             the security token of the authenticated user
     * @return the family details response
     * @throws ResourceNotFoundException if the application or family details
     *                                   do not exist
     * @throws BadRequestException       if the authenticated user does not have
     *                                   access to the application
     */
    @Override
    public FamilyDetailsResponse getFamilyDetails(
            String applicationNumber,
            String token) {

        log.info(
                "Fetching family details for application number: {}",
                applicationNumber);

        Application application =
                getApplication(applicationNumber);

        validateAccess(application, token);

        FamilyDetails family = familyRepository
                .findByApplicationId(application.getId())
                .orElseThrow(() -> {

                    log.warn(
                            "Family details not found for application number: {}",
                            applicationNumber);

                    return new ResourceNotFoundException(
                            "Family details not found.");
                });

        return familyMapper.toResponse(family);
    }

    /**
     * Updates the family details associated with an application.
     *
     * <p>
     * The method validates the application and authenticated user's access
     * before updating the existing family details. The application must
     * be in {@link ApplicationStatus#DRAFT} status to allow modification.
     * </p>
     *
     * @param applicationNumber the application reference number
     * @param request           the request containing the updated family details
     * @param token             the security token of the authenticated user
     * @return the updated family details response
     * @throws ResourceNotFoundException if the application or family details
     *                                   do not exist
     * @throws BadRequestException       if the application cannot be modified
     *                                   by the authenticated user
     */
    @Override
    public FamilyDetailsResponse updateFamilyDetails(
            String applicationNumber,
            FamilyDetailsRequest request,
            String token) {

        log.info(
                "Updating family details for application number: {}",
                applicationNumber);

        Application application =
                getApplication(applicationNumber);

        validateAccess(application, token);

        FamilyDetails family = familyRepository
                .findByApplicationId(application.getId())
                .orElseThrow(() -> {

                    log.warn(
                            "Family details not found for update with application number: {}",
                            applicationNumber);

                    return new ResourceNotFoundException(
                            "Family details not found.");
                });

        family.setMaritalStatus(
                request.getMaritalStatus());

        family.setSpouseName(
                request.getSpouseName());

        family.setNumberOfChildren(
                request.getNumberOfChildren());

        family.setFamilyMembers(
                request.getFamilyMembers());

        familyRepository.save(family);

        log.info(
                "Successfully updated family details for application number: {}",
                applicationNumber);

        return familyMapper.toResponse(family);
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

            CitizenResponse citizen = citizenFeignClient
                    .getCitizenByUserId(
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
}