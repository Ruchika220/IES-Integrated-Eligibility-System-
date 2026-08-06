package com.ies.citizen_service.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ies.citizen_service.dto.CitizenRequest;
import com.ies.citizen_service.dto.CitizenResponse;
import com.ies.citizen_service.dto.CitizenUserRequest;
import com.ies.citizen_service.dto.feign.EmailRequest;
import com.ies.citizen_service.entity.Citizen;
import com.ies.citizen_service.exception.BadRequestException;
import com.ies.citizen_service.exception.DuplicateResourceException;
import com.ies.citizen_service.exception.ResourceNotFoundException;
import com.ies.citizen_service.feign.AuthFeignClient;
import com.ies.citizen_service.feign.NotificationFeignClient;
import com.ies.citizen_service.mapper.CitizenMapper;
import com.ies.citizen_service.repository.CitizenRepository;
import com.ies.citizen_service.security.JwtService;
import com.ies.citizen_service.service.CitizenService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Enterprise service implementation of {@link CitizenService} handling business logic 
 * for citizen profile registration, validation rules, Feign communication, and database mapping[cite: 43].
 *
 * @author IES 
 * @version 1.0
 * @since 2026
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CitizenServiceImpl implements CitizenService {

    private final CitizenMapper citizenMapper;
    private final CitizenRepository citizenRepository;
    private final AuthFeignClient authFeignClient;
    private final JwtService jwtService;
    private final NotificationFeignClient notificationFeignClient;

    @Value("classpath:templates/citizen-registration.html")
    private Resource citizenRegistrationTemplate;
    
    @Value("${frontend.base-url}")
    private String frontendBaseUrl;

    /**
     * Reads a classpath storage asset resource structure context fully down into an un-padded String wrapper[cite: 43].
     *
     * @param resource the Spring Resource template reference targeting static local markup configurations
     * @return the raw content payload translated cleanly as a UTF-8 String template string
     * @throws ResourceNotFoundException if physical file input-output reads miss or collapse during stream setup
     */
    private String readTemplate(Resource resource) {
        try (java.io.InputStream inputStream = resource.getInputStream()) {
            return new String(inputStream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (java.io.IOException e) {
            log.error("Failed to read email template configuration file from classpath.", e);
            throw new ResourceNotFoundException("Failed to read email template from system storage");
        }
    }

    /**
     * Generates a unique sequential tracking identifier string for newly registered citizens[cite: 43].
     *
     * @return the formatted citizen number string
     */
    private String generateCitizenNumber() {
        long count = citizenRepository.count() + 1;
        String citizenNumber = String.format("CIT%06d", count);
        log.debug("Generated new citizen number: {}", citizenNumber);
        return citizenNumber;
    }

    /**
     * Retrieves a citizen profile by its internal database primary key ID.
     *
     * @param id the internal database ID
     * @return a {@link CitizenResponse} carrying profile details
     */
    @Override
    @Transactional(readOnly = true)
    public CitizenResponse getCitizenById(Long id) {
        log.info("Fetching citizen by internal ID: {}", id);
        Citizen citizen = citizenRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Citizen not found with internal ID: {}", id);
                    return new ResourceNotFoundException("Citizen not found");
                });
        return citizenMapper.toResponse(citizen);
    }

    /**
     * Retrieves a complete list of all registered citizen profiles.
     *
     * @return a list of {@link CitizenResponse} objects
     */
    @Override
    @Transactional(readOnly = true)
    public List<CitizenResponse> getAllCitizens() {
        log.info("Fetching all registered citizens");
        return citizenRepository.findAll()
                .stream()
                .map(citizenMapper::toResponse)
                .toList();
    }

    /**
     * Retrieves the profile of the currently logged-in citizen extracted from their auth token.
     *
     * @param token the JWT bearer authorization token
     * @return the citizen's {@link CitizenResponse} profile
     */
    @Override
    @Transactional(readOnly = true)
    public CitizenResponse getLoggedInCitizen(String token) {
        UUID userId = jwtService.extractUserId(token);
        log.info("Fetching profile for logged-in user UUID: {}", userId);

        Citizen citizen = citizenRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    log.warn("Citizen profile not found for user UUID: {}", userId);
                    return new ResourceNotFoundException("Citizen not found");
                });

        return citizenMapper.toResponse(citizen);
    }

    /**
     * Handles public self-registration requests submitted by citizens.
     *
     * @param request the {@link CitizenRequest} payload containing registration particulars
     * @return the created {@link CitizenResponse} record
     */
    @Override
    @Transactional
    public CitizenResponse selfRegisterCitizen(CitizenRequest request) {
        log.info("Initiating self-registration for email: {}", request.getEmail());
        request.setPortalAccess(true);

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            log.error("Self-registration failed: Email is missing");
            throw new BadRequestException("Email is required");
        }

        if (request.getPassword() == null || request.getPassword().isBlank()) {
            log.error("Self-registration failed: Password is missing");
            throw new BadRequestException("Password is required");
        }

        validateCitizen(request);

        Citizen citizen = citizenMapper.toEntity(request);
        citizen.setCitizenNumber(generateCitizenNumber());

        CitizenUserRequest authRequest = new CitizenUserRequest();
        authRequest.setName(request.getFullName());
        authRequest.setEmail(request.getEmail());
        authRequest.setPassword(request.getPassword());
        authRequest.setPhoneNumber(request.getPhoneNumber());

        log.debug("Calling auth-service via Feign to create portal user account");
        UUID userId = authFeignClient.createCitizenUser(authRequest);
        citizen.setUserId(userId);

        Citizen savedCitizen = citizenRepository.save(citizen);
        log.info("Successfully self-registered citizen with number: {} and ID: {}", 
                savedCitizen.getCitizenNumber(), savedCitizen.getId());

        // Dispatch HTML email notification via Notification Service
        sendCitizenRegistrationEmail(savedCitizen);

        return citizenMapper.toResponse(savedCitizen);
    }

    /**
     * Handles offline registration requests executed by administrative case workers.
     *
     * @param request the {@link CitizenRequest} payload containing registration particulars
     * @param token   the authorization bearer token of the case worker
     * @return the created {@link CitizenResponse} record
     */
    @Override
    @Transactional
    public CitizenResponse registerCitizenByCaseWorker(CitizenRequest request, String token) {
        log.info("Initiating offline registration by case worker");

        validateCitizen(request);

        Citizen citizen = citizenMapper.toEntity(request);
        citizen.setCitizenNumber(generateCitizenNumber());

        UUID createdBy = jwtService.extractUserId(token);
        citizen.setCreatedBy(createdBy);

        if (Boolean.TRUE.equals(request.getPortalAccess())) {
            if (request.getEmail() == null || request.getEmail().isBlank()) {
                throw new BadRequestException("Email is required for portal access");
            }
            if (request.getPassword() == null || request.getPassword().isBlank()) {
                throw new BadRequestException("Password is required for portal access");
            }

            CitizenUserRequest authRequest = new CitizenUserRequest();
            authRequest.setName(request.getFullName());
            authRequest.setEmail(request.getEmail());
            authRequest.setPassword(request.getPassword());
            authRequest.setPhoneNumber(request.getPhoneNumber());

            log.debug("Provisioning auth account for offline-registered citizen via Feign");
            UUID userId = authFeignClient.createCitizenUser(authRequest);
            citizen.setUserId(userId);
        }

        Citizen savedCitizen = citizenRepository.save(citizen);
        log.info("Successfully registered citizen via case worker with number: {}", savedCitizen.getCitizenNumber());

        if (savedCitizen.getEmail() != null && !savedCitizen.getEmail().isBlank()) {
            sendCitizenRegistrationEmail(savedCitizen);
        }

        return citizenMapper.toResponse(savedCitizen);
    }

    /**
     * Composes and dispatches the HTML citizen registration email utilizing template variable mapping[cite: 43].
     *
     * @param citizen the successfully saved {@link Citizen} entity
     */
    private void sendCitizenRegistrationEmail(Citizen citizen) {
        try {
        	String portalLink = frontendBaseUrl + "/login";

            String emailBody = readTemplate(citizenRegistrationTemplate)
                    .replace("{{name}}", citizen.getFullName())
                    .replace("{{citizenNumber}}", citizen.getCitizenNumber())
                    .replace("{{link}}", portalLink);

            log.info("Dispatching confirmation HTML payload to notification service for citizen number: {}", citizen.getCitizenNumber());
            
            notificationFeignClient.sendEmail(
                EmailRequest.builder()
                    .to(citizen.getEmail())
                    .subject("IES Registration Successful - Your Citizen Number")
                    .body(emailBody)
                    .build()
            );
        } catch (Exception e) {
            log.error("Failed to send registration notification email to {}: {}", citizen.getEmail(), e.getMessage());
        }
    }

    /**
     * Validates business uniqueness and integrity constraints for incoming citizen requests[cite: 43].
     *
     * @param request the incoming {@link CitizenRequest} payload
     */
    private void validateCitizen(CitizenRequest request) {
        log.debug("Validating uniqueness constraints for citizen details");

        if (request.getEmail() != null
                && !request.getEmail().isBlank()
                && citizenRepository.existsByEmail(request.getEmail())) {
            log.warn("Validation failed: Email already exists: {}", request.getEmail());
            throw new DuplicateResourceException("Email already exists");
        }

        if (citizenRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            log.warn("Validation failed: Phone number already exists");
            throw new DuplicateResourceException("Phone number already exists");
        }

        if (citizenRepository.existsByAadhaarNumber(request.getAadhaarNumber())) {
            log.warn("Validation failed: Government identifier already exists");
            throw new DuplicateResourceException("Aadhaar number already exists");
        }
    }

    /**
     * Retrieves a citizen profile associated with a specific user account UUID.
     *
     * @param userId the user account UUID
     * @return a {@link CitizenResponse} carrying profile details
     */
    @Override
    @Transactional(readOnly = true)
    public CitizenResponse getCitizenByUserId(UUID userId) {
        log.info("Fetching citizen by user UUID: {}", userId);
        Citizen citizen = citizenRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    log.warn("Citizen not found for user UUID: {}", userId);
                    return new ResourceNotFoundException("Citizen not found");
                });

        return citizenMapper.toResponse(citizen);
    }

    /**
     * Retrieves a citizen profile using their unique registration tracking citizen number.
     *
     * @param citizenNumber the system-assigned citizen number
     * @return a {@link CitizenResponse} carrying profile details
     */
    @Override
    @Transactional(readOnly = true)
    public CitizenResponse getCitizenByCitizenNumber(String citizenNumber) {
        log.info("Fetching citizen by citizen number: {}", citizenNumber);
        Citizen citizen = citizenRepository.findByCitizenNumber(citizenNumber)
                .orElseThrow(() -> {
                    log.warn("Citizen not found with number: {}", citizenNumber);
                    return new ResourceNotFoundException("Citizen not found with number: " + citizenNumber);
                });

        return citizenMapper.toResponse(citizen);
    }
}