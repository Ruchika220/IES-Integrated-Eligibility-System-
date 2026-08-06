package com.ies.api_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the API Gateway application.
 * <p>
 * This class acts as the single entry point for all client requests, 
 * handling routing, load balancing, and cross-cutting concerns for microservices.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@SpringBootApplication
public class ApiGatewayApplication {

	/**
	 * Private constructor to hide the implicit public one.
	 */
	private ApiGatewayApplication() {
		// Utility class
	}

	/**
	 * Main method that launches the Spring Boot application.
	 *
	 * @param args command-line arguments passed during startup
	 */
	public static void main(String[] args) {
		SpringApplication.run(ApiGatewayApplication.class, args);
	}

}