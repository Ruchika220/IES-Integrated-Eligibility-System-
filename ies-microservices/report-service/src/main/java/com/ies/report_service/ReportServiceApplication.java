package com.ies.report_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Main entry point for the Report Service application.
 *
 * <p>
 * This class bootstraps the Spring Boot application and enables Feign clients
 * for communication with other microservices within the IES application.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@SpringBootApplication
@EnableFeignClients
public class ReportServiceApplication {

    /**
     * Starts the Report Service Spring Boot application.
     *
     * @param args command-line arguments passed to the application
     */
    public static void main(String[] args) {
        SpringApplication.run(ReportServiceApplication.class, args);
    }
}