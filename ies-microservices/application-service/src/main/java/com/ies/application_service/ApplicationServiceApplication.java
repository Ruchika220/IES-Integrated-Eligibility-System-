package com.ies.application_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Main entry point for the Application Service application.
 * <p>
 * This class boots up the Spring Boot application and enables Feign clients 
 * for declarative REST communication with other microservices.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@SpringBootApplication
@EnableFeignClients
public class ApplicationServiceApplication {

	/**
	 * Private constructor to hide the implicit public one.
	 */
	private ApplicationServiceApplication() {
		// Utility class
	}

	/**
	 * Main method that launches the Spring Boot application.
	 *
	 * @param args command-line arguments passed during startup
	 */
	public static void main(String[] args) {
		SpringApplication.run(ApplicationServiceApplication.class, args);
	}

}