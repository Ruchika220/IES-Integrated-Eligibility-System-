package com.ies.application_service.service.impl;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

import org.springframework.stereotype.Service;

import com.ies.application_service.dto.feign.CitizenResponse;
import com.ies.application_service.dto.request.KidDetailsRequest;
import com.ies.application_service.dto.response.KidDetailsResponse;
import com.ies.application_service.entity.Application;
import com.ies.application_service.entity.KidDetails;
import com.ies.application_service.enums.ApplicationStatus;
import com.ies.application_service.exceptions.BadRequestException;
import com.ies.application_service.exceptions.ResourceNotFoundException;
import com.ies.application_service.feign.CitizenFeignClient;
import com.ies.application_service.helper.ApplicationAuthorizationHelper;
import com.ies.application_service.mapper.KidDetailsMapper;
import com.ies.application_service.repository.ApplicationRepository;
import com.ies.application_service.repository.KidDetailsRepository;
import com.ies.application_service.security.JwtService;
import com.ies.application_service.service.KidDetailsService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Implementation of the {@link KidDetailsService} interface for managing
 * kid details associated with applications.
 *
 * <p>
 * This service handles adding, retrieving, updating, and deleting kid details
 * associated with an application. It also calculates the age of a child based
 * on the provided date of birth and validates application ownership and status
 * before allowing modifications.
 * </p>
 *
 * <p>
 * Citizens are authorized to access only their own applications, while
 * application modifications are permitted only when the application is in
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
public class KidDetailsServiceImpl implements KidDetailsService {

    private final KidDetailsRepository kidRepository;
    private final ApplicationRepository applicationRepository;
    private final KidDetailsMapper kidMapper;
    private final JwtService jwtService;
    private final CitizenFeignClient citizenFeignClient;
    private final ApplicationAuthorizationHelper authorizationHelper;

    /**
     * Adds a new kid's details to an application.
     *
     * <p>
     * The method validates that the application exists and that the
     * authenticated user has access to modify the application. The child's
     * current age is calculated from the provided date of birth before the
     * details are persisted.
     * </p>
     *
     * @param applicationNumber the application reference number
     * @param request           the request containing the kid's details
     * @param token             the security token of the authenticated user
     * @return the newly created kid details response
     * @throws ResourceNotFoundException if the application does not exist
     * @throws BadRequestException       if the application cannot be modified
     */
    @Override
    public KidDetailsResponse addKid(
            String applicationNumber,
            KidDetailsRequest request,
            String token) {

        log.info(
                "Adding kid details for application number: {}",
                applicationNumber);

        Application application =
                getApplication(applicationNumber);

        validateAccess(application, token);

        KidDetails kid = KidDetails.builder()
                .applicationId(application.getId())
                .childName(request.getChildName())
                .gender(request.getGender())
                .dateOfBirth(request.getDateOfBirth())
                .age(calculateAge(request.getDateOfBirth()))
                .aadhaarNumber(request.getAadhaarNumber())
                .build();

        kidRepository.save(kid);

        log.info(
                "Successfully added kid details for application number: {}",
                applicationNumber);

        return kidMapper.toResponse(kid);
    }

    /**
     * Retrieves all kid details associated with an application.
     *
     * <p>
     * The method validates that the application exists and that the
     * authenticated user has permission to access the application before
     * retrieving the associated kid details.
     * </p>
     *
     * @param applicationNumber the application reference number
     * @param token             the security token of the authenticated user
     * @return a list of kid details responses associated with the application
     * @throws ResourceNotFoundException if the application does not exist
     * @throws BadRequestException       if the application cannot be accessed
     */
    @Override
    public List<KidDetailsResponse> getKids(
            String applicationNumber,
            String token) {

        log.info(
                "Fetching kid details for application number: {}",
                applicationNumber);

        Application application =
                getApplication(applicationNumber);

        validateAccess(application, token);

        return kidRepository
                .findByApplicationId(application.getId())
                .stream()
                .map(kidMapper::toResponse)
                .toList();
    }

    /**
     * Updates the details of a specific kid associated with an application.
     *
     * <p>
     * The method validates the application and authenticated user's access,
     * verifies that the specified kid belongs to the application, and updates
     * the kid's details. The child's age is recalculated using the updated
     * date of birth.
     * </p>
     *
     * @param applicationNumber the application reference number
     * @param kidId             the unique identifier of the kid
     * @param request           the request containing the updated kid details
     * @param token             the security token of the authenticated user
     * @return the updated kid details response
     * @throws ResourceNotFoundException if the application or kid does not exist
     * @throws BadRequestException       if the application cannot be modified
     */
    @Override
    public KidDetailsResponse updateKid(
            String applicationNumber,
            Long kidId,
            KidDetailsRequest request,
            String token) {

        log.info(
                "Updating kid details for kid ID: {} and application number: {}",
                kidId,
                applicationNumber);

        Application application =
                getApplication(applicationNumber);

        validateAccess(application, token);

        KidDetails kid = kidRepository
                .findByIdAndApplicationId(
                        kidId,
                        application.getId())
                .orElseThrow(() -> {

                    log.warn(
                            "Kid not found with ID: {} for application number: {}",
                            kidId,
                            applicationNumber);

                    return new ResourceNotFoundException(
                            "Kid not found.");
                });

        kid.setChildName(
                request.getChildName());

        kid.setGender(
                request.getGender());

        kid.setDateOfBirth(
                request.getDateOfBirth());

        kid.setAge(
                calculateAge(request.getDateOfBirth()));

        kid.setAadhaarNumber(
                request.getAadhaarNumber());

        kidRepository.save(kid);

        log.info(
                "Successfully updated kid details for kid ID: {}",
                kidId);

        return kidMapper.toResponse(kid);
    }

    /**
     * Deletes a specific kid from an application.
     *
     * <p>
     * The method validates the application and authenticated user's access,
     * verifies that the specified kid belongs to the application, and then
     * removes the kid details from the database.
     * </p>
     *
     * @param applicationNumber the application reference number
     * @param kidId             the unique identifier of the kid
     * @param token             the security token of the authenticated user
     * @throws ResourceNotFoundException if the application or kid does not exist
     * @throws BadRequestException       if the application cannot be modified
     */
    @Override
    public void deleteKid(
            String applicationNumber,
            Long kidId,
            String token) {

        log.info(
                "Deleting kid with ID: {} for application number: {}",
                kidId,
                applicationNumber);

        Application application =
                getApplication(applicationNumber);

        validateAccess(application, token);

        KidDetails kid = kidRepository
                .findByIdAndApplicationId(
                        kidId,
                        application.getId())
                .orElseThrow(() -> {

                    log.warn(
                            "Kid not found for deletion with ID: {} and application number: {}",
                            kidId,
                            applicationNumber);

                    return new ResourceNotFoundException(
                            "Kid not found.");
                });

        kidRepository.delete(kid);

        log.info(
                "Successfully deleted kid with ID: {}",
                kidId);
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
     * Calculates the current age of a kid based on the provided date of birth.
     *
     * <p>
     * The age is calculated as the number of complete years between the
     * provided date of birth and the current date.
     * </p>
     *
     * @param dob the date of birth of the kid
     * @return the current age in complete years
     */
    private Integer calculateAge(
            LocalDate dob) {

        return Period
                .between(dob, LocalDate.now())
                .getYears();
    }
}