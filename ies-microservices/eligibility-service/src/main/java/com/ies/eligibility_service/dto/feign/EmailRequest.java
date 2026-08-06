package com.ies.eligibility_service.dto.feign;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object representing an incoming email dispatch request payload, 
 * protected by strict validation constraint annotations.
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
public class EmailRequest {

    /**
     * The recipient's electronic mail address. Must match a valid email format pattern.
     */
    @Email(message = "Invalid email")
    @NotBlank(message = "Recipient email is required")
    private String to;

    /**
     * The subject line heading of the email message. Cannot be blank.
     */
    @NotBlank(message = "Subject is required")
    private String subject;

    /**
     * The body content of the email message (supports plain-text or HTML markup). Cannot be blank.
     */
    @NotBlank(message = "Body is required")
    private String body;
}