package com.ies.payment_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.ies.payment_service.dto.feign.EmailRequest;

/**
 * OpenFeign client for communicating with the IES Notification Service.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@FeignClient(name = "notification-service")
public interface NotificationFeignClient {

    /**
     * Dispatches an email notification request to the notification service.
     *
     * @param request the {@link EmailRequest} containing email recipient, subject, and body
     */
    @PostMapping("/notifications/email")
    void sendEmail(
            @RequestBody EmailRequest request);

}