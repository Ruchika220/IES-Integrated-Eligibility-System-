package com.ies.application_service.dto.feign;

import lombok.*;

/**
 * Generic API response wrapper for standardizing REST response payloads.
 *
 * @param <T> the type of data payload carried within the response
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiResponse<T> {

    /** Indicates whether the API operation was successful. */
    private boolean success;

    /** Informational message describing the result of the operation. */
    private String message;

    /** The data payload returned by the API operation. */
    private T data;

    /**
     * Factory method to create a successful API response.
     *
     * @param message success description message
     * @param data    the data payload to return
     * @param <T>     the type of the data payload
     * @return a configured {@link ApiResponse} indicating success
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }

    /**
     * Factory method to create a failed API response.
     *
     * @param message failure description message
     * @param <T>     the type of the data payload
     * @return a configured {@link ApiResponse} indicating failure
     */
    public static <T> ApiResponse<T> failure(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .data(null)
                .build();
    }
}