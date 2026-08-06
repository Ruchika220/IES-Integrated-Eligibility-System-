package com.ies.benefit_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main application class for the IES Benefit Service.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@SpringBootApplication
@EnableFeignClients
@EnableScheduling
public class BenefitServiceApplication {

    /**
     * Main execution entry point for the Spring Boot benefit service application.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(BenefitServiceApplication.class, args);
    }

}