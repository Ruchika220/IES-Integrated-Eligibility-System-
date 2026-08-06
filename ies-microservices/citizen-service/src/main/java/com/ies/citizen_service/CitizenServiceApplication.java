package com.ies.citizen_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Main entry point and bootstrapping configuration class for the Citizen Service microservice.
 * <p>
 * This application handles citizen profile registrations, plan application filings,
 * and communicates securely with downstream services across the IES platform via OpenFeign.
 * </p>
 * <ul>
 *   <li>{@code @SpringBootApplication}: Enables auto-configuration, component scanning, and property binding.</li>
 *   <li>{@code @EnableFeignClients}: Activates Spring Cloud OpenFeign client interface discovery across packages.</li>
 * </ul>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@SpringBootApplication
@EnableFeignClients
public class CitizenServiceApplication {

    /**
     * Main execution method initializing and starting the Spring Boot application context.
     *
     * @param args runtime command-line arguments passed during startup
     */
    public static void main(String[] args) {
        SpringApplication.run(CitizenServiceApplication.class, args);
    }
}