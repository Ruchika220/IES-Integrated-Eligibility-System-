package com.ies.payment_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Main application entry point for the IES Payment Service.
 * Enables Spring Boot auto-configuration and Spring Cloud OpenFeign clients for inter-service communication.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@SpringBootApplication
@EnableFeignClients
public class PaymentServiceApplication {

    /**
     * Main execution method launching the Payment Service Spring Boot application.
     *
     * @param args command line arguments passed during startup
     */
    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}