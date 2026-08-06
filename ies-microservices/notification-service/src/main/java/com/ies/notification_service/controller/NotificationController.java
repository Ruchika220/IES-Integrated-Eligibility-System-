package com.ies.notification_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ies.notification_service.dto.EmailRequest;
import com.ies.notification_service.dto.EmailResponse;
import com.ies.notification_service.service.NotificationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST Controller managing notification triggers and email dispatch routing endpoints.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    /**
     * Service handling the underlying email delivery business logic.
     */
    private final NotificationService notificationService;

    /**
     * Endpoint intercepting email dispatch commands. Validates incoming DTO properties 
     * against structural constraints and delegates execution down to the service layer.
     *
     * @param request the validated {@link EmailRequest} payload containing target email attributes
     * @return a {@link ResponseEntity} wrapping the {@link EmailResponse} with an HTTP 200 OK status
     */
    @PostMapping("/email")
    public ResponseEntity<EmailResponse> sendEmail(@Valid @RequestBody EmailRequest request) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(notificationService.sendEmail(request));
    }
}