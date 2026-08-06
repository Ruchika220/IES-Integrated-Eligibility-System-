package com.ies.citizen_service.dto.feign;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object representing an electronic mail dispatch request payload 
 * utilized by OpenFeign clients to communicate with the notification service.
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
     * The recipient's electronic mail address.
     */
    private String to;

    /**
     * The subject line heading of the email message.
     */
    private String subject;

    /**
     * The body content of the email message (supports plain-text or HTML markup).
     */
    private String body;
}