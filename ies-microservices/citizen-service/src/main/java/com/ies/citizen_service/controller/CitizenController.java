package com.ies.citizen_service.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ies.citizen_service.dto.CitizenRequest;
import com.ies.citizen_service.dto.CitizenResponse;
import com.ies.citizen_service.service.CitizenService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST Controller exposing endpoints for citizen profile management, 
 * self-registration, case worker offline intake, and identifier lookups.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@RestController
@RequestMapping("/citizens")
@RequiredArgsConstructor
public class CitizenController {

    /**
     * Service layer component handling citizen business logic processing.
     */
    private final CitizenService citizenService;

    /**
     * Handles public self-registration requests submitted directly by citizens.
     *
     * @param request the validated {@link CitizenRequest} payload containing profile particulars
     * @return a {@link ResponseEntity} wrapping the created {@link CitizenResponse} with an HTTP 201 Created status
     */
    @PostMapping("/register")
    public ResponseEntity<CitizenResponse> selfRegisterCitizen(
            @Valid @RequestBody CitizenRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(citizenService.selfRegisterCitizen(request));
    }

    /**
     * Handles offline citizen registration requests executed by administrative case workers.
     *
     * @param authHeader the authorization bearer token extracted from the request header
     * @param request    the validated {@link CitizenRequest} payload containing profile particulars
     * @return a {@link ResponseEntity} wrapping the created {@link CitizenResponse} with an HTTP 201 Created status
     */
    @PostMapping
    public ResponseEntity<CitizenResponse> registerCitizenByCaseWorker(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody CitizenRequest request) {

        String token = authHeader.substring(7);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(citizenService.registerCitizenByCaseWorker(request, token));
    }

    /**
     * Retrieves a specific citizen profile by its database primary key identifier.
     *
     * @param id the unique database ID of the citizen
     * @return a {@link ResponseEntity} wrapping the matching {@link CitizenResponse}
     */
    @GetMapping("/{id}")
    public ResponseEntity<CitizenResponse> getCitizen(@PathVariable Long id) {

        return ResponseEntity.ok(citizenService.getCitizenById(id));
    }

    /**
     * Retrieves a complete list of all registered citizen profiles across the system.
     *
     * @return a {@link ResponseEntity} wrapping a list of {@link CitizenResponse} objects
     */
    @GetMapping
    public ResponseEntity<List<CitizenResponse>> getAllCitizens() {

        return ResponseEntity.ok(citizenService.getAllCitizens());
    }

    /**
     * Retrieves the profile details of the currently authenticated citizen user.
     *
     * @param authHeader the authorization bearer token extracted from the request header
     * @return a {@link ResponseEntity} wrapping the citizen's {@link CitizenResponse} profile
     */
    @GetMapping("/me")
    public ResponseEntity<CitizenResponse> getMyProfile(
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.substring(7);

        return ResponseEntity.ok(citizenService.getLoggedInCitizen(token));
    }

    /**
     * Retrieves a citizen profile linked to a specific user account UUID.
     *
     * @param userId the unique account UUID associated with the citizen
     * @return a {@link ResponseEntity} wrapping the matching {@link CitizenResponse}
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<CitizenResponse> getCitizenByUserId(
            @PathVariable UUID userId) {

        return ResponseEntity.ok(
                citizenService.getCitizenByUserId(userId));
    }

    /**
     * Retrieves a citizen profile using their unique system-assigned citizen identification number.
     *
     * @param citizenNumber the unique registration tracking number of the citizen
     * @return a {@link ResponseEntity} wrapping the matching {@link CitizenResponse}
     */
    @GetMapping("/number/{citizenNumber}")
    public ResponseEntity<CitizenResponse> getCitizenByCitizenNumber(
            @PathVariable String citizenNumber) {

        return ResponseEntity.ok(
                citizenService.getCitizenByCitizenNumber(citizenNumber));
    }
    
    /**
     * Internal endpoint to retrieve a citizen profile by its database identifier.
     *
     * @param id the unique database ID of the citizen
     * @return a {@link ResponseEntity} wrapping the matching {@link CitizenResponse}
     */
    @GetMapping("/internal/{id}")
    public ResponseEntity<CitizenResponse> getInternalCitizen(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                citizenService.getCitizenById(id));
    }
}