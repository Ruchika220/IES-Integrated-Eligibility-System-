package com.ies.application_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.ies.application_service.filter.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;

/**
 * Security configuration class for managing application endpoint access, 
 * stateless sessions, and JWT filter integration.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * Configures the security filter chain for HTTP requests.
     *
     * @param http the HttpSecurity to modify
     * @return the built SecurityFilterChain
     * @throws Exception if an error occurs during setup
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth

                        // =====================================================
                        // Public APIs
                        // =====================================================
                        .requestMatchers("/actuator/**").hasRole("ADMIN")

                        // =====================================================
                        // Internal APIs (Service-to-Service Communication)
                        // =====================================================
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/applications/internal/status/**")
                        .permitAll()
                        
                        .requestMatchers(
                                HttpMethod.GET,
                                "/applications/internal/*/summary")
                        .permitAll()

                        // =====================================================
                        // Application Worker / Admin Specific APIs (Place First)
                        // =====================================================
                        .requestMatchers(
                                HttpMethod.GET,
                                "/applications")
                        .hasAnyRole("CASE_WORKER", "ADMIN")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/applications/status/**")
                        .hasAnyRole("CASE_WORKER", "ADMIN")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/applications/citizen/**")
                        .hasAnyRole("CASE_WORKER", "ADMIN")

                        // =====================================================
                        // Citizen & General Application APIs
                        // =====================================================
                        .requestMatchers(
                                HttpMethod.POST,
                                "/applications")
                        .hasRole("CITIZEN")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/applications/manual")
                        .hasAnyRole("ADMIN", "CASE_WORKER")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/applications/*/submit")
                        .hasAnyRole("CITIZEN", "CASE_WORKER", "ADMIN")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/applications/**")
                        .hasAnyRole("CITIZEN", "CASE_WORKER", "ADMIN")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/applications/**")
                        .hasAnyRole("CASE_WORKER", "ADMIN", "CITIZEN")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/applications/**")
                        .hasAnyRole("CITIZEN", "CASE_WORKER", "ADMIN")

                        // =====================================================
                        // Income APIs
                        // =====================================================
                        .requestMatchers("/income-details/**")
                        .hasAnyRole("CITIZEN", "CASE_WORKER", "ADMIN")

                        // =====================================================
                        // Education APIs
                        // =====================================================
                        .requestMatchers("/education-details/**")
                        .hasAnyRole("CITIZEN", "CASE_WORKER", "ADMIN")

                        // =====================================================
                        // Family APIs
                        // =====================================================
                        .requestMatchers("/family-details/**")
                        .hasAnyRole("CITIZEN", "CASE_WORKER", "ADMIN")

                        // =====================================================
                        // Kid APIs
                        // =====================================================
                        .requestMatchers("/kids/**")
                        .hasAnyRole("CITIZEN", "CASE_WORKER", "ADMIN")

                        // =====================================================
                        // Bank APIs
                        // =====================================================
                        .requestMatchers("/bank-details/**")
                        .hasAnyRole("CITIZEN", "CASE_WORKER", "ADMIN")

                        // =====================================================
                        // Secure Everything Else
                        // =====================================================
                        .anyRequest()
                        .authenticated()
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}