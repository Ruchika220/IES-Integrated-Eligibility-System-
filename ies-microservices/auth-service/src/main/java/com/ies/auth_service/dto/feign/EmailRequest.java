package com.ies.auth_service.dto.feign;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object representing the payload sent to the external Notification/Email Service.
 * <p>
 * This class captures the foundational fields required by Feign clients to route and 
 * transmit system alerts, onboarding notifications, or credential recovery instructions.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 13]
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailRequest {

	/**
	 * The recipient's destination email address.
	 */
	private String to;

	/**
	 * The title or subject line header string for the email message.
	 */
	private String subject;

	/**
	 * The main message contents or textual payload (can include HTML templates or plain-text).
	 */
	private String body;

}