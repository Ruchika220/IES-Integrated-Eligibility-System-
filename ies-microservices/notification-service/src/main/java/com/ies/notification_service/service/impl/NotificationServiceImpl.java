package com.ies.notification_service.service.impl;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.ies.notification_service.dto.EmailRequest;
import com.ies.notification_service.dto.EmailResponse;
import com.ies.notification_service.service.NotificationService;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;

/**
 * Enterprise service implementation of {@link NotificationService} responsible for 
 * constructing and dispatching rich HTML electronic mail messages using Spring's 
 * {@link JavaMailSender} utility framework.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    /**
     * Spring Mail sender component used to establish SMTP connections and transmit messages.
     */
    private final JavaMailSender mailSender;

    /**
     * Assembles a MIME-compliant email message from the provided request parameters, 
     * enforces UTF-8 character encoding, enables HTML parsing, and dispatches it over SMTP.
     *
     * @param request the {@link EmailRequest} payload containing the recipient address, subject, and body content
     * @return an {@link EmailResponse} containing a success confirmation status message
     * @throws RuntimeException if a {@link MessagingException} occurs during message creation or transmission
     */
    @Override
    public EmailResponse sendEmail(EmailRequest request) {
        try {
            MimeMessage message = mailSender.createMimeMessage();

            // Initialize helper with multipart support enabled and UTF-8 encoding configuration
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(request.getTo());
            helper.setSubject(request.getSubject());
            
            // Set body text and pass 'true' to signal that the content contains HTML markup
            helper.setText(request.getBody(), true);

            mailSender.send(message);

            return EmailResponse.builder()
                    .message("Email sent successfully.")
                    .build();

        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send HTML email notification", e);
        }
    }
}