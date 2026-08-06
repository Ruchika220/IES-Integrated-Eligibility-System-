package com.bank.bank_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Bank Service Spring Boot application.
 * Responsible for bootstrapping and launching the application.
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
@SpringBootApplication
public class BankServiceApplication {

	/**
	 * Main method that starts the Spring Boot application.
	 *
	 * @param args command-line arguments passed during startup
	 */
	public static void main(String[] args) {
		SpringApplication.run(BankServiceApplication.class, args);
	}

}