package com.ies.eligibility_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.ies.eligibility_service.filter.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;

/**
 * Web Security configuration class for the Eligibility Service microservice.
 * <p>
 * Enforces stateless session management, role-based access control (RBAC) 
 * for evaluation and retrieval endpoints, disables CSRF, and registers the custom JWT filter.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    /**
     * Interceptor filter used to extract, parse, and validate JSON Web Tokens from inbound HTTP headers.
     */
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * Constructs and configures the HTTP {@link SecurityFilterChain} rule matrix mapping 
     * eligibility microservice endpoints to authorized security roles.
     *
     * @param http the {@link HttpSecurity} builder payload used to assemble security chains
     * @return the fully compiled {@link SecurityFilterChain} instance
     * @throws Exception if a configuration error occurs during compilation
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                // Disable CSRF since authentication relies on stateless JWT tokens
                .csrf(csrf -> csrf.disable())

                // Enforce stateless session management policy
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // Define role-based access control rules for eligibility operations
                .authorizeHttpRequests(auth -> auth

                        // Public actuator health and monitoring endpoints
                        .requestMatchers("/actuator/**").hasRole("ADMIN")

                        // Eligibility evaluation restricted to ADMIN and CASE_WORKER roles
                        .requestMatchers(HttpMethod.POST, "/eligibility/evaluate")
                        .hasAnyRole("ADMIN", "CASE_WORKER")

                        // Worker/Admin can view all eligibility results by internal ID
                        .requestMatchers(HttpMethod.GET, "/eligibility/{applicationId}")
                        .hasAnyRole("ADMIN", "CASE_WORKER")

                        // Citizens, workers, and admins can view eligibility results by application number
                        .requestMatchers(HttpMethod.GET, "/eligibility/application/**")
                        .hasAnyRole("ADMIN", "CASE_WORKER", "CITIZEN")

                        // Catch-all: Require authentication for any other route
                        .anyRequest().authenticated()
                )

                // Mount custom JWT filter ahead of standard authentication mechanisms
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}