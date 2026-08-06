package com.ies.benefit_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.ies.benefit_service.filter.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;

/**
 * Spring Security configuration class enforcing stateless session management,
 * URL-based authorization rules, and JWT filter integration.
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
     * Configures the security filter chain for HTTP security protocols.
     *
     * @param http the {@link HttpSecurity} builder
     * @return the configured {@link SecurityFilterChain}
     * @throws Exception if an error occurs during configuration
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http.csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth

                        // Health Check
                        .requestMatchers("/actuator/**").hasRole("ADMIN")

                        // Benefits API
                        // Allow both ADMIN and CASE_WORKER to read benefits
                        .requestMatchers(HttpMethod.GET, "/benefits")
                        .hasAnyRole("ADMIN", "CASE_WORKER")
                        
                        .requestMatchers(HttpMethod.GET, "/benefits/**")
                        .hasAnyRole("ADMIN", "CASE_WORKER")

                        // Allow only ADMIN to create benefits
                        .requestMatchers(HttpMethod.POST, "/benefits/**")
                        .hasRole("ADMIN")

                        // All other requests require authentication
                        .anyRequest().authenticated())

                .addFilterBefore(jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}