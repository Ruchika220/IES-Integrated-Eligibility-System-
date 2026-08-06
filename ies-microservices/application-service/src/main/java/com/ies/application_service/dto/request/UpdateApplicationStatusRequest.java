package com.ies.application_service.dto.request;

import com.ies.application_service.enums.ApplicationStatus;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object representing a request to update an application's status[cite: 18].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateApplicationStatusRequest {

    /** The new status to be applied to the application[cite: 18]. */
    @NotNull(message = "Application status is required")
    private ApplicationStatus status;

    /** Remarks regarding the status change[cite: 18]. */
    private String remarks;
}