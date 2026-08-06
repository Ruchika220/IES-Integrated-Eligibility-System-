package com.ies.payment_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.ies.payment_service.filter.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;

/**
 * Enterprise security configuration class for the IES Payment Service.
 * Configures stateless session management, CSRF protection policies, endpoint
 * authorization rules, and integrates the custom JWT authentication filter.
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
	 * Configures and returns the security filter chain bean establishing HTTP
	 * security rules.
	 *
	 * @param http the {@link HttpSecurity} object to configure
	 * @return the built {@link SecurityFilterChain} instance
	 * @throws Exception if an error occurs during security configuration building
	 */
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

		http.csrf(csrf -> csrf.disable())

				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

				.authorizeHttpRequests(auth -> auth

						// Health Check
						.requestMatchers("/actuator/**").hasRole("ADMIN")

						// ==========================
						// Payment APIs
						// ==========================

						// Initiate Payment
						.requestMatchers(HttpMethod.POST, "/payments/initiate").permitAll()

						// Complete Payment
						.requestMatchers(HttpMethod.POST, "/payments/*/complete").permitAll()

						// Regenerate Payment Link
						.requestMatchers(HttpMethod.POST, "/payments/*/regenerate").permitAll()

						// View Payment Details
						.requestMatchers(HttpMethod.GET, "/payments/**").hasAnyRole("ADMIN")
						.requestMatchers(HttpMethod.GET, "/payments/application/**").hasAnyRole("ADMIN", "CASE_WORKER")
						.anyRequest().authenticated())

				.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}
}