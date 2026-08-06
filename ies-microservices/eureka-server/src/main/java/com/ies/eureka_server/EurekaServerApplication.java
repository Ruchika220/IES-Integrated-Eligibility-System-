package com.ies.eureka_server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Main entry point for the Eureka Server application.
 * <p>
 * This class uses Spring Boot and Spring Cloud Netflix Eureka to set up 
 * a service registry server for microservices discovery.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {

	/**
	 * Private constructor to hide the implicit public one.
	 */
	private EurekaServerApplication() {
		// Utility class
	}

	/**
	 * Main method that launches the Spring Boot application.
	 *
	 * @param args command-line arguments passed during startup
	 */
	public static void main(String[] args) {
		SpringApplication.run(EurekaServerApplication.class, args);
	}

}