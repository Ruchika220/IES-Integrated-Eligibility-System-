package com.ies.application_service.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Data Transfer Object representing a request to manually create an application by a worker[cite: 12].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Data
public class CreateManualApplicationRequest {

    /** The unique identifier of the citizen[cite: 12]. */
    @NotNull
    private Long citizenId;

    /** The unique identifier of the plan[cite: 12]. */
    @NotNull
    private Long planId;

}