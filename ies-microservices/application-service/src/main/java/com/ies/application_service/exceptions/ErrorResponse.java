package com.ies.application_service.exceptions;

import java.time.LocalDateTime;
import java.util.Map;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Standardized Data Transfer Object carrying error details for API exception responses.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Getter
@Setter
@Builder
public class ErrorResponse {

    /**
     * The timestamp when the error exception occurred.
     */
    private LocalDateTime timestamp;

    /**
     * The HTTP response status code value.
     */
    private int status;

    /**
     * A descriptive error message summarizing the failure cause.
     */
    private String message;

    /**
     * A key-value map detailing field-specific validation failure reasons, if applicable.
     */
    private Map<String, String> errors;
}