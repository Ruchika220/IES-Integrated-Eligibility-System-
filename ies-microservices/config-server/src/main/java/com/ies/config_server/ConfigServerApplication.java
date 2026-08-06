package com.ies.config_server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * Main entry point for the Centralized Configuration Server application.
 * <p>
 * This class uses Spring Boot and Spring Cloud Config Server to provide 
 * externalized configuration properties for all microservices across the network.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@SpringBootApplication
@EnableConfigServer
public class ConfigServerApplication {

	/**
	 * Private constructor to hide the implicit public one.
	 */
	private ConfigServerApplication() {
		// Utility class
	}

	/**
	 * Main method that launches the Spring Boot application.
	 *
	 * @param args command-line arguments passed during startup
	 */
	public static void main(String[] args) {
		SpringApplication.run(ConfigServerApplication.class, args);
	}

}