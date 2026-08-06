package com.ies.plan_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point and bootstrapping configuration class for the Plan Service microservice.
 * <p>
 * This application handles welfare benefit plan configurations, creation, updates, 
 * and lifecycle status tracking across the IES platform.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@SpringBootApplication
public class PlanServiceApplication {

    /**
     * Private constructor to hide the implicit public one.
     */
    private PlanServiceApplication() {
        // Utility class
    }

    /**
     * Main execution method initializing and starting the Spring Boot application context.
     *
     * @param args runtime command-line arguments passed during startup
     */
    public static void main(String[] args) {
        SpringApplication.run(PlanServiceApplication.class, args);
    }
}