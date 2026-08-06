package com.ies.application_service.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ies.application_service.dto.feign.CitizenResponse;
import com.ies.application_service.dto.feign.InitiatePaymentRequest;
import com.ies.application_service.dto.feign.PlanResponse;
import com.ies.application_service.dto.request.CreateApplicationRequest;
import com.ies.application_service.dto.request.CreateManualApplicationRequest;
import com.ies.application_service.dto.request.UpdateApplicationRequest;
import com.ies.application_service.dto.request.UpdateApplicationStatusRequest;
import com.ies.application_service.dto.response.ApplicationResponse;
import com.ies.application_service.dto.response.ApplicationSummaryResponse;
import com.ies.application_service.dto.response.BankDetailsResponse;
import com.ies.application_service.dto.response.EducationDetailsResponse;
import com.ies.application_service.dto.response.FamilyDetailsResponse;
import com.ies.application_service.dto.response.IncomeDetailsResponse;
import com.ies.application_service.dto.response.KidDetailsResponse;
import com.ies.application_service.entity.Application;
import com.ies.application_service.entity.FamilyDetails;
import com.ies.application_service.enums.ApplicationSource;
import com.ies.application_service.enums.ApplicationStatus;
import com.ies.application_service.exceptions.BadRequestException;
import com.ies.application_service.exceptions.ResourceNotFoundException;
import com.ies.application_service.feign.CitizenFeignClient;
import com.ies.application_service.feign.PaymentFeignClient;
import com.ies.application_service.feign.PlanFeignClient;
import com.ies.application_service.helper.ApplicationAuthorizationHelper;
import com.ies.application_service.helper.ApplicationValidationHelper;
import com.ies.application_service.mapper.ApplicationMapper;
import com.ies.application_service.mapper.BankDetailsMapper;
import com.ies.application_service.mapper.EducationDetailsMapper;
import com.ies.application_service.mapper.FamilyDetailsMapper;
import com.ies.application_service.mapper.IncomeDetailsMapper;
import com.ies.application_service.mapper.KidDetailsMapper;
import com.ies.application_service.repository.ApplicationRepository;
import com.ies.application_service.repository.BankDetailsRepository;
import com.ies.application_service.repository.EducationDetailsRepository;
import com.ies.application_service.repository.FamilyDetailsRepository;
import com.ies.application_service.repository.IncomeDetailsRepository;
import com.ies.application_service.repository.KidDetailsRepository;
import com.ies.application_service.security.JwtService;
import com.ies.application_service.service.ApplicationService;
import com.ies.application_service.util.ApplicationNumberGenerator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Implementation of the {@link ApplicationService} interface for managing
 * applications and their related operations.
 *
 * <p>
 * This service handles application creation, retrieval, updating, submission,
 * deletion, status management, validation, and summary generation. It also
 * coordinates with citizen, plan, and payment services through Feign clients.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final CitizenFeignClient citizenFeignClient;
    private final PlanFeignClient planFeignClient;
    private final PaymentFeignClient paymentFeignClient;
    private final ApplicationMapper applicationMapper;
    private final ApplicationNumberGenerator applicationNumberGenerator;
    private final JwtService jwtService;
    private final ApplicationValidationHelper validationHelper;
    private final ApplicationAuthorizationHelper authorizationHelper;
    private final IncomeDetailsRepository incomeRepository;
    private final EducationDetailsRepository educationRepository;
    private final FamilyDetailsRepository familyRepository;
    private final KidDetailsRepository kidRepository;
    private final BankDetailsRepository bankRepository;
    private final IncomeDetailsMapper incomeMapper;
    private final EducationDetailsMapper educationMapper;
    private final FamilyDetailsMapper familyMapper;
    private final KidDetailsMapper kidMapper;
    private final BankDetailsMapper bankMapper;

    /**
     * Creates a new application for a citizen with portal access.
     *
     * <p>
     * The authenticated citizen is identified using the JWT token. The method
     * validates the citizen's portal access, verifies the selected plan, and
     * prevents duplicate non-rejected applications for the same plan.
     * </p>
     *
     * @param request the request containing the plan details
     * @param token   the security token of the authenticated citizen
     * @return the newly created application response
     * @throws BadRequestException if the citizen is not found, does not have
     *                             portal access, or has already applied for
     *                             the selected plan
     */
    @Override
    public ApplicationResponse createCitizenApplication(
            CreateApplicationRequest request,
            String token) {

        log.info("Creating citizen application for plan ID: {}", request.getPlanId());

        UUID userId = jwtService.extractUserId(token);

        CitizenResponse citizen = citizenFeignClient.getCitizenByUserId(userId);

        if (citizen == null) {
            log.warn("Citizen not found for user ID: {}", userId);
            throw new BadRequestException("Citizen not found.");
        }

        if (!Boolean.TRUE.equals(citizen.getPortalAccess())) {
            log.warn("Citizen with ID: {} does not have portal access", citizen.getId());
            throw new BadRequestException("Citizen does not have portal access.");
        }

        PlanResponse plan = planFeignClient.getInternalPlanById(request.getPlanId());

        validationHelper.validatePlan(plan);

        // Prevent duplicate applications for the same plan by the same citizen
        boolean alreadyApplied = applicationRepository.findByCitizenId(citizen.getId()).stream()
                .anyMatch(app -> app.getPlanId().equals(plan.getId())
                        && app.getStatus() != ApplicationStatus.REJECTED);

        if (alreadyApplied) {
            log.warn(
                    "Citizen ID {} attempted duplicate application for plan ID {}",
                    citizen.getId(),
                    plan.getId());

            throw new BadRequestException("You have already applied for this plan.");
        }

        Application application = Application.builder()
                .applicationNumber(applicationNumberGenerator.generate())
                .citizenId(citizen.getId())
                .planId(plan.getId())
                .status(ApplicationStatus.DRAFT)
                .source(ApplicationSource.CITIZEN)
                .createdBy(userId)
                .submittedAt(null)
                .remarks(null)
                .build();

        applicationRepository.save(application);

        log.info(
                "Successfully created citizen application with number: {}",
                application.getApplicationNumber());

        return applicationMapper.toResponse(application, citizen, plan);
    }

    /**
     * Creates a new application manually on behalf of a citizen by a worker.
     *
     * <p>
     * The method validates the citizen and selected plan before creating the
     * application in {@link ApplicationStatus#DRAFT} status. The authenticated
     * worker is recorded as the creator of the application.
     * </p>
     *
     * @param request the request containing the citizen ID and plan ID
     * @param token   the security token of the authenticated worker
     * @return the newly created application response
     * @throws BadRequestException if the citizen is not found or the selected
     *                             plan is invalid
     */
    @Override
    public ApplicationResponse createWorkerApplication(
            CreateManualApplicationRequest request,
            String token) {

        log.info(
                "Creating manual worker application for citizen ID: {} and plan ID: {}",
                request.getCitizenId(),
                request.getPlanId());

        CitizenResponse citizen = citizenFeignClient.getCitizenById(request.getCitizenId());

        if (citizen == null) {
            log.warn("Citizen not found for ID: {}", request.getCitizenId());
            throw new BadRequestException("Citizen not found.");
        }

        PlanResponse plan = planFeignClient.getInternalPlanById(request.getPlanId());

        validationHelper.validatePlan(plan);

        UUID workerUserId = jwtService.extractUserId(token);

        Application application = Application.builder()
                .applicationNumber(applicationNumberGenerator.generate())
                .citizenId(citizen.getId())
                .planId(plan.getId())
                .status(ApplicationStatus.DRAFT)
                .source(ApplicationSource.WORKER)
                .createdBy(workerUserId)
                .build();

        applicationRepository.save(application);

        log.info(
                "Successfully created worker application with number: {}",
                application.getApplicationNumber());

        return applicationMapper.toResponse(application, citizen, plan);
    }

    /**
     * Retrieves all applications belonging to the currently authenticated citizen.
     *
     * @param token the security token of the authenticated citizen
     * @return a list of application responses belonging to the citizen
     */
    @Override
    public List<ApplicationResponse> getMyApplications(String token) {

        log.info("Fetching applications for currently authenticated user");

        UUID userId = jwtService.extractUserId(token);

        CitizenResponse citizen = citizenFeignClient.getCitizenByUserId(userId);

        return applicationRepository.findByCitizenId(citizen.getId())
                .stream()
                .map(application -> {

                    PlanResponse plan =
                            planFeignClient.getInternalPlanById(application.getPlanId());

                    return applicationMapper.toResponse(application, citizen, plan);
                })
                .collect(Collectors.toList());
    }

    /**
     * Retrieves an application using its application number.
     *
     * <p>
     * Citizens can retrieve only applications that belong to them. Users with
     * other authorized roles can retrieve applications for the associated citizen.
     * </p>
     *
     * @param applicationNumber the application reference number
     * @param token             the security token of the authenticated user
     * @return the requested application response
     * @throws ResourceNotFoundException if the application does not exist
     * @throws BadRequestException       if a citizen attempts to access an
     *                                   application that does not belong to them
     */
    @Override
    public ApplicationResponse getApplication(
            String applicationNumber,
            String token) {

        log.info("Fetching application details for number: {}", applicationNumber);

        Application application = getApplicationEntity(applicationNumber);

        String role = jwtService.extractRole(token);

        CitizenResponse owner;

        if ("CITIZEN".equals(role)) {

            CitizenResponse currentCitizen = getCurrentCitizen(token);

            authorizationHelper.validateCitizenOwnership(application, currentCitizen);

            owner = currentCitizen;

        } else {

            owner = citizenFeignClient.getCitizenById(application.getCitizenId());
        }

        PlanResponse plan = getPlan(application.getPlanId());

        return applicationMapper.toResponse(application, owner, plan);
    }

    /**
     * Updates an existing application with the provided application details.
     *
     * <p>
     * Citizens can update only their own applications. The authorization helper
     * validates whether the authenticated user has permission to modify the
     * application.
     * </p>
     *
     * @param applicationNumber the application reference number
     * @param request           the request containing the updated application details
     * @param token             the security token of the authenticated user
     * @return the updated application response
     * @throws ResourceNotFoundException if the application or selected plan does not exist
     * @throws BadRequestException       if the user does not have permission to update
     *                                   the application
     */
    @Override
    public ApplicationResponse updateApplication(
            String applicationNumber,
            UpdateApplicationRequest request,
            String token) {

        log.info("Updating application with number: {}", applicationNumber);

        Application application = getApplicationEntity(applicationNumber);

        String role = jwtService.extractRole(token);

        CitizenResponse currentCitizen = null;

        if ("CITIZEN".equals(role)) {

            currentCitizen = getCurrentCitizen(token);

            authorizationHelper.validateCitizenOwnership(application, currentCitizen);
        }

        authorizationHelper.validateUpdatePermission(role, application);

        PlanResponse plan = getPlan(request.getPlanId());

        application.setPlanId(plan.getId());
        application.setRemarks(request.getRemarks());

        application = applicationRepository.save(application);

        log.info(
                "Successfully updated application with number: {}",
                applicationNumber);

        CitizenResponse owner;

        if ("CITIZEN".equals(role)) {
            owner = currentCitizen;
        } else {
            owner = citizenFeignClient.getCitizenById(application.getCitizenId());
        }

        return applicationMapper.toResponse(application, owner, plan);
    }

    /**
     * Submits a draft application after validating all mandatory application sections.
     *
     * <p>
     * Once submitted, the application status is changed to
     * {@link ApplicationStatus#SUBMITTED} and the submission timestamp is recorded.
     * The payment service is then notified to initiate payment processing.
     * </p>
     *
     * @param applicationNumber the application reference number
     * @param token             the security token of the authenticated user
     * @return the submitted application response
     * @throws ResourceNotFoundException if the application does not exist
     * @throws BadRequestException       if the application is not in draft status
     *                                   or mandatory sections are missing
     */
    @Override
    public ApplicationResponse submitApplication(
            String applicationNumber,
            String token) {

        log.info("Submitting application with number: {}", applicationNumber);

        Application application = getApplicationEntity(applicationNumber);

        String role = jwtService.extractRole(token);

        CitizenResponse owner;

        if ("CITIZEN".equals(role)) {

            owner = getCurrentCitizen(token);

            authorizationHelper.validateCitizenOwnership(application, owner);

        } else {

            owner = citizenFeignClient.getCitizenById(application.getCitizenId());
        }

        if (application.getStatus() != ApplicationStatus.DRAFT) {
            log.warn(
                    "Attempted to submit non-draft application with number: {}",
                    applicationNumber);

            throw new BadRequestException("Only draft applications can be submitted.");
        }

        validateApplicationSections(application);

        application.setStatus(ApplicationStatus.SUBMITTED);
        application.setSubmittedAt(LocalDateTime.now());

        application = applicationRepository.save(application);

        log.info(
                "Application status updated to SUBMITTED for number: {}",
                applicationNumber);

        try {

            InitiatePaymentRequest paymentReq = InitiatePaymentRequest.builder()
                    .applicationNumber(applicationNumber)
                    .build();

            paymentFeignClient.initiatePayment(paymentReq);

            log.info(
                    "Payment initiation triggered successfully for application number: {}",
                    applicationNumber);

        } catch (Exception e) {

            log.error(
                    "Failed to initiate payment for application number: {}",
                    applicationNumber,
                    e);
        }

        PlanResponse plan = getPlan(application.getPlanId());

        return applicationMapper.toResponse(application, owner, plan);
    }

    /**
     * Retrieves all applications using pagination.
     *
     * <p>
     * Applications are sorted by creation time in descending order, with the
     * newest applications appearing first.
     * </p>
     *
     * @param page the zero-based page number
     * @param size the number of applications per page
     * @return a paginated collection of application responses
     */
    @Override
    public Page<ApplicationResponse> getAllApplications(
            int page,
            int size) {

        log.info(
                "Fetching all applications with page: {} and size: {}",
                page,
                size);

        Pageable pageable =
                PageRequest.of(page, size, Sort.by("createdAt").descending());

        return applicationRepository.findAll(pageable)
                .map(application -> {

                    CitizenResponse citizen =
                            citizenFeignClient.getCitizenById(application.getCitizenId());

                    PlanResponse plan =
                            planFeignClient.getInternalPlanById(application.getPlanId());

                    return applicationMapper.toResponse(application, citizen, plan);
                });
    }

    /**
     * Retrieves applications filtered by their current status using pagination.
     *
     * @param status the application status used as the filter
     * @param page   the zero-based page number
     * @param size   the number of applications per page
     * @return a paginated collection of application responses matching the status
     */
    @Override
    public Page<ApplicationResponse> getApplicationsByStatus(
            ApplicationStatus status,
            int page,
            int size) {

        log.info(
                "Fetching applications by status: {} with page: {} and size: {}",
                status,
                page,
                size);

        Pageable pageable =
                PageRequest.of(page, size, Sort.by("createdAt").descending());

        return applicationRepository.findByStatus(status, pageable)
                .map(application -> {

                    CitizenResponse citizen =
                            citizenFeignClient.getCitizenById(application.getCitizenId());

                    PlanResponse plan =
                            planFeignClient.getInternalPlanById(application.getPlanId());

                    return applicationMapper.toResponse(application, citizen, plan);
                });
    }

    /**
     * Retrieves all applications associated with a specific citizen.
     *
     * @param citizenId the unique identifier of the citizen
     * @return a list of application responses associated with the citizen
     */
    @Override
    public List<ApplicationResponse> getApplicationsByCitizen(Long citizenId) {

        log.info("Fetching applications for citizen ID: {}", citizenId);

        return applicationRepository.findByCitizenId(citizenId)
                .stream()
                .map(application -> {

                    CitizenResponse citizen =
                            citizenFeignClient.getCitizenById(application.getCitizenId());

                    PlanResponse plan =
                            planFeignClient.getInternalPlanById(application.getPlanId());

                    return applicationMapper.toResponse(application, citizen, plan);
                })
                .toList();
    }

    /**
     * Deletes a draft application and all of its associated application details.
     *
     * <p>
     * Citizens can delete only their own applications. Only applications in
     * {@link ApplicationStatus#DRAFT} status can be deleted.
     * </p>
     *
     * @param applicationNumber the application reference number
     * @param token             the security token of the authenticated user
     * @throws ResourceNotFoundException if the application does not exist
     * @throws BadRequestException       if the application is not in draft status
     *                                   or the citizen does not own it
     */
    @Override
    @Transactional
    public void deleteApplication(
            String applicationNumber,
            String token) {

        log.info("Deleting application with number: {}", applicationNumber);

        Application application = getApplicationEntity(applicationNumber);

        String role = jwtService.extractRole(token);

        if ("CITIZEN".equals(role)) {

            CitizenResponse currentCitizen = getCurrentCitizen(token);

            authorizationHelper.validateCitizenOwnership(application, currentCitizen);
        }

        if (application.getStatus() != ApplicationStatus.DRAFT) {

            log.warn(
                    "Attempted to delete non-draft application with number: {}",
                    applicationNumber);

            throw new BadRequestException("Only draft applications can be deleted.");
        }

        Long applicationId = application.getId();

        incomeRepository.deleteByApplicationId(applicationId);
        educationRepository.deleteByApplicationId(applicationId);
        familyRepository.deleteByApplicationId(applicationId);
        kidRepository.deleteByApplicationId(applicationId);
        bankRepository.deleteByApplicationId(applicationId);

        applicationRepository.delete(application);

        log.info(
                "Successfully deleted application with number: {}",
                applicationNumber);
    }

    /**
     * Retrieves a comprehensive summary of an application and its associated
     * income, education, family, child, and bank details.
     *
     * <p>
     * Citizens can retrieve summaries only for their own applications.
     * </p>
     *
     * @param applicationNumber the application reference number
     * @param token             the security token of the authenticated user
     * @return a comprehensive application summary response
     * @throws ResourceNotFoundException if the application does not exist
     * @throws BadRequestException       if the citizen does not own the application
     */
    @Override
    public ApplicationSummaryResponse getApplicationSummary(
            String applicationNumber,
            String token) {

        log.info(
                "Fetching summary for application number: {}",
                applicationNumber);

        Application application = getApplicationEntity(applicationNumber);

        String role = jwtService.extractRole(token);

        CitizenResponse owner;

        if ("CITIZEN".equals(role)) {

            owner = getCurrentCitizen(token);

            authorizationHelper.validateCitizenOwnership(application, owner);

        } else {

            owner = citizenFeignClient.getCitizenById(application.getCitizenId());
        }

        PlanResponse plan = getPlan(application.getPlanId());

        ApplicationResponse applicationResponse =
                applicationMapper.toResponse(application, owner, plan);

        IncomeDetailsResponse income =
                incomeRepository.findByApplicationId(application.getId())
                        .map(incomeMapper::toResponse)
                        .orElse(null);

        EducationDetailsResponse education =
                educationRepository.findByApplicationId(application.getId())
                        .map(educationMapper::toResponse)
                        .orElse(null);

        FamilyDetailsResponse family =
                familyRepository.findByApplicationId(application.getId())
                        .map(familyMapper::toResponse)
                        .orElse(null);

        List<KidDetailsResponse> kids =
                kidRepository.findByApplicationId(application.getId())
                        .stream()
                        .map(kidMapper::toResponse)
                        .toList();

        BankDetailsResponse bank =
                bankRepository.findByApplicationId(application.getId())
                        .map(bankMapper::toResponse)
                        .orElse(null);

        return ApplicationSummaryResponse.builder()
                .application(applicationResponse)
                .income(income)
                .education(education)
                .family(family)
                .kids(kids)
                .bank(bank)
                .build();
    }

    /**
     * Updates the status and optional remarks of an application through an
     * authenticated user request.
     *
     * @param applicationNumber the application reference number
     * @param request           the request containing the new application status
     *                           and optional remarks
     * @param token             the security token of the authenticated user
     * @return the updated application response
     * @throws ResourceNotFoundException if the application does not exist
     * @throws BadRequestException       if a citizen attempts to update an
     *                                   application that does not belong to them
     */
    @Override
    @Transactional
    public ApplicationResponse updateApplicationStatus(
            String applicationNumber,
            UpdateApplicationStatusRequest request,
            String token) {

        log.info(
                "Updating status for application number: {} to status: {}",
                applicationNumber,
                request.getStatus());

        Application application = getApplicationEntity(applicationNumber);

        application.setStatus(request.getStatus());

        if (request.getRemarks() != null
                && !request.getRemarks().isBlank()) {

            application.setRemarks(request.getRemarks());
        }

        application = applicationRepository.save(application);

        String role = jwtService.extractRole(token);

        CitizenResponse citizen = new CitizenResponse();

        if ("CITIZEN".equals(role)) {

            citizen = getCurrentCitizen(token);

            authorizationHelper.validateCitizenOwnership(application, citizen);
        }

        PlanResponse plan = getPlan(application.getPlanId());

        return applicationMapper.toResponse(application, citizen, plan);
    }

    /**
     * Retrieves an application entity using its application number.
     *
     * @param applicationNumber the application reference number
     * @return the application entity
     * @throws ResourceNotFoundException if no application exists with the
     *                                   specified application number
     */
    private Application getApplicationEntity(String applicationNumber) {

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
     * Retrieves the citizen associated with the currently authenticated user.
     *
     * <p>
     * For users with the CITIZEN role, the current citizen profile is retrieved.
     * For other roles, the citizen is resolved using the user ID extracted from
     * the JWT token.
     * </p>
     *
     * @param token the security token of the authenticated user
     * @return the current citizen response
     */
    private CitizenResponse getCurrentCitizen(String token) {

        UUID userId = jwtService.extractUserId(token);

        String role = jwtService.extractRole(token);

        if ("CITIZEN".equals(role)) {

            return citizenFeignClient.getMyProfile();
        }

        return citizenFeignClient.getCitizenByUserId(userId);
    }

    /**
     * Retrieves and validates a plan using its unique identifier.
     *
     * @param planId the unique identifier of the plan
     * @return the validated plan response
     * @throws BadRequestException if the plan is invalid or unavailable
     */
    private PlanResponse getPlan(Long planId) {

        PlanResponse plan =
                planFeignClient.getInternalPlanById(planId);

        validationHelper.validatePlan(plan);

        return plan;
    }

    /**
     * Validates that all mandatory sections of an application have been completed
     * before submission.
     *
     * <p>
     * Income, education, family, and bank details are mandatory. Child details
     * are mandatory when the family details indicate that the citizen has one
     * or more children.
     * </p>
     *
     * @param application the application whose details must be validated
     * @throws BadRequestException       if any mandatory application section is missing
     * @throws ResourceNotFoundException if family details are unexpectedly unavailable
     */
    private void validateApplicationSections(Application application) {

        Long applicationId = application.getId();

        if (!incomeRepository.existsByApplicationId(applicationId)) {

            log.warn(
                    "Validation failed: Income details missing for application ID: {}",
                    applicationId);

            throw new BadRequestException(
                    "Income details are required.");
        }

        if (!educationRepository.existsByApplicationId(applicationId)) {

            log.warn(
                    "Validation failed: Education details missing for application ID: {}",
                    applicationId);

            throw new BadRequestException(
                    "Education details are required.");
        }

        if (!familyRepository.existsByApplicationId(applicationId)) {

            log.warn(
                    "Validation failed: Family details missing for application ID: {}",
                    applicationId);

            throw new BadRequestException(
                    "Family details are required.");
        }

        if (!bankRepository.existsByApplicationId(applicationId)) {

            log.warn(
                    "Validation failed: Bank details missing for application ID: {}",
                    applicationId);

            throw new BadRequestException(
                    "Bank details are required.");
        }

        FamilyDetails family =
                familyRepository.findByApplicationId(applicationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Family details not found."));

        if (family.getNumberOfChildren() > 0
                && kidRepository.findByApplicationId(applicationId).isEmpty()) {

            log.warn(
                    "Validation failed: Kid details missing for application ID: {} despite having children",
                    applicationId);

            throw new BadRequestException(
                    "Kid details are required.");
        }
    }

    /**
     * Retrieves an internal comprehensive summary of an application.
     *
     * <p>
     * This method is intended for internal service-to-service communication
     * and retrieves citizen information using the internal citizen service API.
     * </p>
     *
     * @param applicationNumber the application reference number
     * @return the comprehensive application summary response
     * @throws ResourceNotFoundException if the application does not exist
     */
    @Override
    @Transactional(readOnly = true)
    public ApplicationSummaryResponse getInternalApplicationSummary(
            String applicationNumber) {

        log.info(
                "Fetching internal summary for application number: {}",
                applicationNumber);

        Application application =
                getApplicationEntity(applicationNumber);

        CitizenResponse citizen =
                citizenFeignClient.getInternalCitizenById(
                        application.getCitizenId());

        PlanResponse plan =
                getPlan(application.getPlanId());

        ApplicationResponse applicationResponse =
                applicationMapper.toResponse(
                        application,
                        citizen,
                        plan);

        IncomeDetailsResponse income =
                incomeRepository.findByApplicationId(application.getId())
                        .map(incomeMapper::toResponse)
                        .orElse(null);

        EducationDetailsResponse education =
                educationRepository.findByApplicationId(application.getId())
                        .map(educationMapper::toResponse)
                        .orElse(null);

        FamilyDetailsResponse family =
                familyRepository.findByApplicationId(application.getId())
                        .map(familyMapper::toResponse)
                        .orElse(null);

        List<KidDetailsResponse> kids =
                kidRepository.findByApplicationId(application.getId())
                        .stream()
                        .map(kidMapper::toResponse)
                        .toList();

        BankDetailsResponse bank =
                bankRepository.findByApplicationId(application.getId())
                        .map(bankMapper::toResponse)
                        .orElse(null);

        return ApplicationSummaryResponse.builder()
                .application(applicationResponse)
                .income(income)
                .education(education)
                .family(family)
                .kids(kids)
                .bank(bank)
                .build();
    }

    /**
     * Updates the status and optional remarks of an application internally.
     *
     * <p>
     * This method is intended for internal service-to-service communication
     * and does not require an authentication token.
     * </p>
     *
     * @param applicationNumber the application reference number
     * @param request           the request containing the new application status
     *                           and optional remarks
     * @return the updated application response
     * @throws ResourceNotFoundException if the application does not exist
     */
    @Override
    @Transactional
    public ApplicationResponse updateInternalApplicationStatus(
            String applicationNumber,
            UpdateApplicationStatusRequest request) {

        log.info(
                "Internally updating status for application number: {} to status: {}",
                applicationNumber,
                request.getStatus());

        Application application =
                getApplicationEntity(applicationNumber);

        application.setStatus(request.getStatus());

        if (request.getRemarks() != null
                && !request.getRemarks().isBlank()) {

            application.setRemarks(request.getRemarks());
        }

        application = applicationRepository.save(application);

        CitizenResponse citizen =
                citizenFeignClient.getInternalCitizenById(
                        application.getCitizenId());

        PlanResponse plan =
                getPlan(application.getPlanId());

        return applicationMapper.toResponse(
                application,
                citizen,
                plan);
    }
}