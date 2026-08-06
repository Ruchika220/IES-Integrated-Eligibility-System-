package com.ies.report_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.ies.report_service.filter.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;

/**
 * Configuration class for securing the Report Service application.
 *
 * <p>
 * Configures Spring Security to use stateless JWT-based authentication and
 * defines role-based access rules for actuator and report endpoints.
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

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * Configures the security filter chain for the Report Service.
     *
     * <p>
     * Disables CSRF protection, configures stateless session management,
     * restricts endpoints based on user roles, and adds the JWT authentication
     * filter before the default username-password authentication filter.
     * </p>
     *
     * @param http the {@link HttpSecurity} object used to configure web security
     * @return the configured {@link SecurityFilterChain}
     * @throws Exception if an error occurs while configuring HTTP security
     */
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http.csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/**").hasRole("ADMIN")
                        .requestMatchers("/reports/**")
                        .hasAnyRole("ADMIN", "CASE_WORKER")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}