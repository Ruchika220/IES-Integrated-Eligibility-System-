package com.ies.notification_service.service;

import com.ies.notification_service.dto.EmailRequest;
import com.ies.notification_service.dto.EmailResponse;

/**
 * Business service interface defining core electronic mail handling operations.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface NotificationService {

    /**
     * Orchestrates the email building, validation, and delivery pipeline using the provided parameters.
     *
     * @param request the {@link EmailRequest} payload containing target email attributes
     * @return an {@link EmailResponse} containing status feedback details
     */
    EmailResponse sendEmail(EmailRequest request);
}