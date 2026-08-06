package com.ies.citizen_service.feign;

import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.ies.citizen_service.dto.CitizenUserRequest;

/**
 * OpenFeign client interface facilitating secure service-to-service communication 
 * with the {@code auth-service} microservice for user account registration[cite: 33].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@FeignClient(name = "auth-service")
public interface AuthFeignClient {

    /**
     * Invokes the authentication service endpoint to create a linked user account for a citizen[cite: 33].
     *
     * @param request the {@link CitizenUserRequest} payload containing user account credentials
     * @return the unique UUID assigned to the newly created user account
     */
    @PostMapping("/auth/citizen")
    UUID createCitizenUser(@RequestBody CitizenUserRequest request);
}