package com.ies.benefit_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.ies.benefit_service.dto.feign.EmailRequest;

/**
 * OpenFeign client for communicating with the notification-service microservice.[cite: 9]
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@FeignClient(name = "notification-service")
public interface NotificationFeignClient {

    /**
     * Sends an email notification via the notification service.[cite: 9]
     *
     * @param request the {@link EmailRequest} containing email content and recipient details[cite: 9]
     */
    @PostMapping("/notifications/email")
    void sendEmail(
            @RequestBody EmailRequest request);

}