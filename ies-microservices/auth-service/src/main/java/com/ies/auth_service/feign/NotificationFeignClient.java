package com.ies.auth_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.ies.auth_service.dto.feign.EmailRequest;

/**
 * Declarative OpenFeign HTTP client responsible for orchestrating cross-service 
 * communication with the Notification Microservice.
 * <p>
 * This proxy automates the assembly and routing of synchronous REST requests targeting 
 * the notification infrastructure registry without manual HTTP client management.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 24]
 */
@FeignClient(name = "notification-service")
public interface NotificationFeignClient {

	/**
	 * Dispatches an electronic mail notification request payload to the target service node.
	 * <p>
	 * Used across the authentication ecosystem to delegate systemic email operations, 
	 * such as routing user onboarding summaries or password validation links.
	 * </p>
	 *
	 * @param request the {@link EmailRequest} containing destination fields, headers, and body context[cite: 24]
	 */
	@PostMapping("/notifications/email")
	void sendEmail(@RequestBody EmailRequest request);

}