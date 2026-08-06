package com.ies.plan_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.ies.plan_service.filter.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;

/**
 * Web Security configuration class for the Plan Service microservice.
 * <p>
 * This configuration enforces stateless sessions, secures endpoints using 
 * role-based access control (RBAC) where administrative privileges are required 
 * for mutations, disables CSRF, and registers the custom JWT authentication filter.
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
     * plan microservice endpoints to authorized security roles.
     *
     * @param http the {@link HttpSecurity} builder payload used to assemble security chains
     * @return the fully compiled {@link SecurityFilterChain} instance
     * @throws Exception if a configuration error occurs during compilation
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth
                        // 1. Actuator Endpoints (Admin only)
                        .requestMatchers("/actuator/**").hasRole("ADMIN")
                        
                        // 2. Internal Microservice Endpoints (Permit all / Service-to-Service)
                        .requestMatchers(HttpMethod.GET, "/plans/internal/**").permitAll()

                        // 3. Administrative Mutation Endpoints (Admin only)
                        .requestMatchers(HttpMethod.POST, "/plans").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/plans/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/plans/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/plans/**").hasRole("ADMIN")

                        // 4. Standard Read-Only Endpoints (Authenticated users)
                        .requestMatchers(HttpMethod.GET, "/plans/**").authenticated()

                        // 5. Catch-all Rule
                        .anyRequest().authenticated()
                )
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}