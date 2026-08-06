package com.ies.eligibility_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Main entry point and bootstrapping configuration class for the Eligibility Service microservice.
 * <p>
 * This application handles welfare benefit eligibility evaluation, processing rules, 
 * and eligibility status determinations across the IES platform.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class EligibilityServiceApplication {

    /**
     * Main execution method initializing and starting the Spring Boot application context.
     *
     * @param args runtime command-line arguments passed during startup
     */
    public static void main(String[] args) {
        SpringApplication.run(EligibilityServiceApplication.class, args);
    }
}