package com.ies.application_service.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Data Transfer Object representing a request to update an application[cite: 17].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Data
public class UpdateApplicationRequest {

    /** The updated plan identifier[cite: 17]. */
    @NotNull(message = "Plan Id is required.")
    private Long planId;

    /** Additional remarks for the application update[cite: 17]. */
    private String remarks;

}