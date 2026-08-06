package com.ies.application_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ies.application_service.dto.request.KidDetailsRequest;
import com.ies.application_service.dto.response.KidDetailsResponse;
import com.ies.application_service.service.KidDetailsService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST controller for managing children/kid details associated with an application.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@RestController
@RequestMapping("/applications/{applicationNumber}/kids")
@RequiredArgsConstructor
public class KidDetailsController {

    private final KidDetailsService kidDetailsService;

    /**
     * Adds a kid to an application.
     *
     * @param applicationNumber the application identifier
     * @param authHeader the authorization bearer token header
     * @param request the kid details payload
     * @return the created kid details response
     */
    @PostMapping
    public ResponseEntity<KidDetailsResponse> addKid(
            @PathVariable String applicationNumber,
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody KidDetailsRequest request) {

        String token = authHeader.substring(7);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(kidDetailsService.addKid(
                        applicationNumber,
                        request,
                        token));
    }

    /**
     * Retrieves all kids associated with an application.
     *
     * @param applicationNumber the application identifier
     * @param authHeader the authorization bearer token header
     * @return list of kid details responses
     */
    @GetMapping
    public ResponseEntity<List<KidDetailsResponse>> getKids(
            @PathVariable String applicationNumber,
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.substring(7);

        return ResponseEntity.ok(
                kidDetailsService.getKids(
                        applicationNumber,
                        token));
    }

    /**
     * Updates details of a specific kid.
     *
     * @param applicationNumber the application identifier
     * @param kidId the kid identifier
     * @param authHeader the authorization bearer token header
     * @param request the kid details update payload
     * @return the updated kid details response
     */
    @PutMapping("/{kidId}")
    public ResponseEntity<KidDetailsResponse> updateKid(
            @PathVariable String applicationNumber,
            @PathVariable Long kidId,
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody KidDetailsRequest request) {

        String token = authHeader.substring(7);

        return ResponseEntity.ok(
                kidDetailsService.updateKid(
                        applicationNumber,
                        kidId,
                        request,
                        token));
    }

    /**
     * Deletes a specific kid from an application.
     *
     * @param applicationNumber the application identifier
     * @param kidId the kid identifier
     * @param authHeader the authorization bearer token header
     * @return no content response
     */
    @DeleteMapping("/{kidId}")
    public ResponseEntity<Void> deleteKid(
            @PathVariable String applicationNumber,
            @PathVariable Long kidId,
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.substring(7);

        kidDetailsService.deleteKid(
                applicationNumber,
                kidId,
                token);

        return ResponseEntity.noContent().build();
    }
}