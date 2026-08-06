package com.ies.citizen_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.ies.citizen_service.filter.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;

/**
 * Web Security configuration class for the Citizen Service microservice.
 * <p>
 * This configuration establishes stateless session management, secures REST API endpoints 
 * using role-based access control (RBAC), disables Cross-Site Request Forgery (CSRF) for 
 * stateless operations, and mounts the specialized JWT authentication filter interceptor.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    /**
     * Interceptor filter used to extract, parse, and validate JSON Web Tokens from inbound HTTP headers[cite: 25].
     */
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * Constructs and configures the HTTP {@link SecurityFilterChain} rule matrix mapping 
     * microservice endpoints to specific authorized security roles[cite: 25].
     *
     * @param http the {@link HttpSecurity} builder payload used to assemble security chains
     * @return the fully compiled {@link SecurityFilterChain} instance
     * @throws Exception if a configuration error occurs during compilation
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                // Disable CSRF because authentication relies on stateless JWT tokens rather than session cookies[cite: 25]
                .csrf(csrf -> csrf.disable())

                // Enforce stateless session lifecycles to prevent Spring Security from maintaining HTTP sessions[cite: 25]
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // Define endpoint-specific authorization rules and granular access conditions
                .authorizeHttpRequests(auth -> auth
                        
                        // Internal microservice communication: Allow public access for internal service discovery calls[cite: 25]
                        .requestMatchers(
                                HttpMethod.GET,
                                "/citizens/internal/**")
                        .permitAll()
                        
                        // Actuator metrics and health monitoring endpoints: Restrict access solely to users with the ADMIN role[cite: 25]
                        .requestMatchers("/actuator/**").hasRole("ADMIN")

                        // Public registration endpoints: Allow anonymous entry for online self-registration pipelines[cite: 25]
                        .requestMatchers(HttpMethod.POST, "/citizens/register").permitAll()

                        // Citizen profile operations: Accessible exclusively by authenticated principals holding the CITIZEN role[cite: 25]
                        .requestMatchers("/citizens/me").hasRole("CITIZEN")

                        // Platform internal lookup routines: Accessible by admins, case workers, and citizens[cite: 25]
                        .requestMatchers(HttpMethod.GET, "/citizens/user/**")
                        .hasAnyRole("ADMIN", "CASE_WORKER", "CITIZEN")

                        // Back-office administration and offline registration workflows[cite: 25]
                        .requestMatchers(HttpMethod.POST, "/citizens").hasAnyRole("ADMIN", "CASE_WORKER")
                        .requestMatchers(HttpMethod.GET, "/citizens").hasAnyRole("ADMIN", "CASE_WORKER")
                        .requestMatchers(HttpMethod.GET, "/citizens/{id}").hasAnyRole("ADMIN", "CASE_WORKER")
                        .requestMatchers(HttpMethod.GET, "/citizens/number/**").hasAnyRole("ADMIN", "CASE_WORKER")

                        // Core application and profile data entry segments: Require any valid authenticated bearer token[cite: 25]
                        .requestMatchers(
                                "/applications/**",
                                "/income-details/**",
                                "/education-details/**",
                                "/family-details/**",
                                "/kids/**",
                                "/bank-details/**"
                        ).authenticated()

                        // Catch-all policy: Secure any unmapped or miscellaneous platform endpoint routes[cite: 25]
                        .anyRequest().authenticated()
                )

                // Place the custom JWT token validator filter ahead of the default UsernamePassword filter layer[cite: 25]
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}