package com.ies.notification_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Notification Service microservice.
 * <p>
 * Responsible for handling asynchronous and synchronous notification triggers 
 * across the IES ecosystem, including secure email dispatch routines.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@SpringBootApplication
public class NotificationServiceApplication {

    /**
     * Main execution method launching the Spring Boot application context.
     *
     * @param args runtime command-line arguments passed during startup
     */
    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}