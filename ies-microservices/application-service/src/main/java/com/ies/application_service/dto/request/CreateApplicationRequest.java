package com.ies.application_service.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Data Transfer Object representing a request to create a citizen application[cite: 11].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Data
public class CreateApplicationRequest {

    /** The unique identifier of the plan[cite: 11]. */
    @NotNull
    private Long planId;

}