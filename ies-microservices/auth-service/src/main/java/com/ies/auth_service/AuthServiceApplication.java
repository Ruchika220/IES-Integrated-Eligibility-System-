package com.ies.auth_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main entry point for the Authentication Service application.
 * <p>
 * This class bootstraps the Spring Boot application context and enables essential
 * enterprise capabilities including auto-configuration, Feign clients for inter-service communication, 
 * and scheduled task execution.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@SpringBootApplication
@EnableFeignClients
@EnableScheduling
public class AuthServiceApplication {

	/**
	 * Private constructor to hide the implicit public one.
	 */
	private AuthServiceApplication() {
		// Utility class
	}

	/**
	 * Main method that launches the Spring Boot application.
	 *
	 * @param args command-line arguments passed during startup
	 */
	public static void main(String[] args) {
		SpringApplication.run(AuthServiceApplication.class, args);
	}

}