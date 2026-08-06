package com.ies.auth_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.ies.auth_service.security.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;

/**
 * Core security configuration class for the Authentication Service.
 * <p>
 * Applies application-wide security constraints, managing stateless sessions,
 * password hashing strategies, and Role-Based Access Control (RBAC) endpoint
 * rules.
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
	 * Custom filter responsible for extracting and validating JWT tokens.
	 */
	private final JwtAuthenticationFilter jwtAuthenticationFilter;

	/**
	 * Configures the primary security filter chain for HTTP web requests.
	 *
	 * @param http the {@link HttpSecurity} builder used to modify security settings
	 * @return the configured {@link SecurityFilterChain}
	 * @throws Exception if an error occurs during configuration
	 */
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.cors(Customizer.withDefaults()).csrf(csrf -> csrf.disable())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers(HttpMethod.OPTIONS, "/**")
						.permitAll()
						
						.requestMatchers(
								"/auth/login", 
								"/auth/citizen", 
								"/auth/forgot-password",
								"/auth/reset-password",
								"auth/logout")
						.permitAll()
						
						.requestMatchers("/actuator/**")
						.hasRole("ADMIN")
						
						.requestMatchers(
								"/auth/register", 
								"/auth/email/**", 
								"/auth/case-workers", 
								"/auth/*/status")
						.hasRole("ADMIN")
						
						.anyRequest()
						.authenticated())
				.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	/**
	 * Provides a secure cryptographic password encoder using BCrypt.
	 *
	 * @return a {@link BCryptPasswordEncoder} instance
	 */
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

}