package com.ies.application_service.helper;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import com.ies.application_service.dto.feign.CitizenResponse;
import com.ies.application_service.entity.Application;
import com.ies.application_service.enums.ApplicationStatus;
import com.ies.application_service.exceptions.BadRequestException;

/**
 * Helper component for validating application ownership and user permissions[cite: 41].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Component
public class ApplicationAuthorizationHelper {

    /**
     * Validates that the citizen owns the given application[cite: 41].
     *
     * @param application the application to check[cite: 41]
     * @param citizen the citizen response to verify against[cite: 41]
     */
    public void validateCitizenOwnership(
            Application application,
            CitizenResponse citizen) {

        if (!application.getCitizenId().equals(citizen.getId())) {
            throw new AccessDeniedException(
                    "You are not allowed to access this application.");
        }

    }

    /**
     * Validates whether a user with a specific role has permission to update an application[cite: 41].
     *
     * @param role the role of the user[cite: 41]
     * @param application the application being updated[cite: 41]
     */
    public void validateUpdatePermission(
            String role,
            Application application) {

        if ("CITIZEN".equals(role)) {

            if (application.getStatus() != ApplicationStatus.DRAFT) {

                throw new BadRequestException(
                        "Only draft applications can be updated.");

            }

            return;
        }

        if ("CASE_WORKER".equals(role)
                || "ADMIN".equals(role)) {

            if (application.getStatus() == ApplicationStatus.DRAFT
                    || application.getStatus() == ApplicationStatus.UNDER_REVIEW) {
                return;
            }

            throw new BadRequestException(
                    "Application cannot be updated.");

        }

        throw new AccessDeniedException("Access denied.");

    }

    /**
     * Validates citizen-specific access to an application[cite: 41].
     *
     * @param application the application to check[cite: 41]
     * @param citizen the citizen response[cite: 41]
     * @param role the role of the user[cite: 41]
     */
    public void validateCitizenAccess(
            Application application,
            CitizenResponse citizen,
            String role) {

        if ("CITIZEN".equals(role)) {

            validateCitizenOwnership(application, citizen);

        }

    }
}