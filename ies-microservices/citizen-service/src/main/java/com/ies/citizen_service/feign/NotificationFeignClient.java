package com.ies.citizen_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.ies.citizen_service.dto.feign.EmailRequest;

/**
 * OpenFeign client interface facilitating secure service-to-service communication 
 * with the {@code notification-service} microservice for electronic mail dispatch[cite: 34].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@FeignClient(name = "notification-service")
public interface NotificationFeignClient {

    /**
     * Dispatches an asynchronous or synchronous email notification request 
     * to the notification service endpoint[cite: 34].
     *
     * @param request the {@link EmailRequest} payload containing recipient details and email contents
     */
    @PostMapping("/notifications/email")
    void sendEmail(@RequestBody EmailRequest request);
}