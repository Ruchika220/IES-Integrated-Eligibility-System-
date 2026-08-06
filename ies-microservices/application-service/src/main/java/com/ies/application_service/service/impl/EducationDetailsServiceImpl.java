package com.ies.application_service.service.impl;

import org.springframework.stereotype.Service;

import com.ies.application_service.dto.feign.CitizenResponse;
import com.ies.application_service.dto.request.EducationDetailsRequest;
import com.ies.application_service.dto.response.EducationDetailsResponse;
import com.ies.application_service.entity.Application;
import com.ies.application_service.entity.EducationDetails;
import com.ies.application_service.enums.ApplicationStatus;
import com.ies.application_service.exceptions.BadRequestException;
import com.ies.application_service.exceptions.ResourceNotFoundException;
import com.ies.application_service.feign.CitizenFeignClient;
import com.ies.application_service.helper.ApplicationAuthorizationHelper;
import com.ies.application_service.mapper.EducationDetailsMapper;
import com.ies.application_service.repository.ApplicationRepository;
import com.ies.application_service.repository.EducationDetailsRepository;
import com.ies.application_service.security.JwtService;
import com.ies.application_service.service.EducationDetailsService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Implementation of the {@link EducationDetailsService} interface for managing
 * education details associated with applications.
 *
 * <p>
 * This service handles adding, retrieving, and updating education details
 * for applications. It also validates application ownership and ensures
 * that education details can only be modified while the application is in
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
public class EducationDetailsServiceImpl implements EducationDetailsService {

    private final EducationDetailsRepository educationRepository;
    private final ApplicationRepository applicationRepository;
    private final EducationDetailsMapper educationMapper;
    private final JwtService jwtService;
    private final CitizenFeignClient citizenFeignClient;
    private final ApplicationAuthorizationHelper authorizationHelper;

    /**
     * Adds education details to an application.
     *
     * <p>
     * The method validates that the application exists, verifies that the
     * authenticated user has access to modify the application, and ensures
     * that education details have not already been added.
     * </p>
     *
     * @param applicationNumber the application reference number
     * @param request           the request containing the education details
     * @param token             the security token of the authenticated user
     * @return the newly created education details response
     * @throws ResourceNotFoundException if the application does not exist
     * @throws BadRequestException       if education details already exist or
     *                                   the application cannot be modified
     */
    @Override
    public EducationDetailsResponse addEducationDetails(
            String applicationNumber,
            EducationDetailsRequest request,
            String token) {

        log.info(
                "Adding education details for application number: {}",
                applicationNumber);

        Application application =
                getApplication(applicationNumber);

        validateAccess(application, token);

        if (educationRepository.existsByApplicationId(application.getId())) {

            log.warn(
                    "Education details already exist for application ID: {}",
                    application.getId());

            throw new BadRequestException(
                    "Education details already exist.");
        }

        EducationDetails education = EducationDetails.builder()
                .applicationId(application.getId())
                .highestQualification(request.getHighestQualification())
                .universityName(request.getUniversityName())
                .passingYear(request.getPassingYear())
                .percentage(request.getPercentage())
                .build();

        educationRepository.save(education);

        log.info(
                "Successfully added education details for application number: {}",
                applicationNumber);

        return educationMapper.toResponse(education);
    }

    /**
     * Retrieves the education details associated with an application.
     *
     * <p>
     * The method validates the existence of the application and ensures
     * that the authenticated user has permission to access the application.
     * </p>
     *
     * @param applicationNumber the application reference number
     * @param token             the security token of the authenticated user
     * @return the education details response
     * @throws ResourceNotFoundException if the application or education details
     *                                   do not exist
     * @throws BadRequestException       if the authenticated user does not have
     *                                   access to the application
     */
    @Override
    public EducationDetailsResponse getEducationDetails(
            String applicationNumber,
            String token) {

        log.info(
                "Fetching education details for application number: {}",
                applicationNumber);

        Application application =
                getApplication(applicationNumber);

        validateAccess(application, token);

        EducationDetails education = educationRepository
                .findByApplicationId(application.getId())
                .orElseThrow(() -> {

                    log.warn(
                            "Education details not found for application number: {}",
                            applicationNumber);

                    return new ResourceNotFoundException(
                            "Education details not found.");
                });

        return educationMapper.toResponse(education);
    }

    /**
     * Updates the education details associated with an application.
     *
     * <p>
     * The method validates the application and authenticated user's access
     * before updating the existing education details. The application must
     * be in {@link ApplicationStatus#DRAFT} status to allow modification.
     * </p>
     *
     * @param applicationNumber the application reference number
     * @param request           the request containing the updated education details
     * @param token             the security token of the authenticated user
     * @return the updated education details response
     * @throws ResourceNotFoundException if the application or education details
     *                                   do not exist
     * @throws BadRequestException       if the application cannot be modified
     *                                   by the authenticated user
     */
    @Override
    public EducationDetailsResponse updateEducationDetails(
            String applicationNumber,
            EducationDetailsRequest request,
            String token) {

        log.info(
                "Updating education details for application number: {}",
                applicationNumber);

        Application application =
                getApplication(applicationNumber);

        validateAccess(application, token);

        EducationDetails education = educationRepository
                .findByApplicationId(application.getId())
                .orElseThrow(() -> {

                    log.warn(
                            "Education details not found for update with application number: {}",
                            applicationNumber);

                    return new ResourceNotFoundException(
                            "Education details not found.");
                });

        education.setHighestQualification(
                request.getHighestQualification());

        education.setUniversityName(
                request.getUniversityName());

        education.setPassingYear(
                request.getPassingYear());

        education.setPercentage(
                request.getPercentage());

        educationRepository.save(education);

        log.info(
                "Successfully updated education details for application number: {}",
                applicationNumber);

        return educationMapper.toResponse(education);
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