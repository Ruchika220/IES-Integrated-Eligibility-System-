package com.ies.auth_service.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.ies.auth_service.repository.BlacklistedTokenRepository;
import com.ies.auth_service.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * Custom security filter intercepting every incoming HTTP request execution thread.
 * <p>
 * Extends {@link OncePerRequestFilter} to guarantee a single execution per request. 
 * This filter extracts Bearer tokens from authorization headers, validates structural integrity 
 * against a token blacklist registry, decodes identity payloads, and binds authenticated 
 * principals directly into the thread-local {@link SecurityContextHolder}.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 29]
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	/**
	 * Service provisioning token building, signing, and property extraction workflows.
	 */
	private final JwtService jwtService;

	/**
	 * Service infrastructure querying user tracking parameters.
	 */
	private final CustomUserDetailsService userDetailsService;

	/**
	 * Repository storing revoked and invalidated access token traces.
	 */
	private final BlacklistedTokenRepository blacklistedTokenRepository;

	/**
	 * Inspects target HTTP request wrappers to evaluate, process, and attach secure credentials.
	 *
	 * @param request the incoming {@link HttpServletRequest} containing parameters and headers
	 * @param response the outbound {@link HttpServletResponse} carrying execution status logs
	 * @param filterChain downstream routing engine orchestrating sequential filter execution steps
	 * @throws ServletException if any operational or network exception interrupts standard filter parsing
	 * @throws IOException if a low-level stream write failure occurs during manual error handling responses[cite: 29]
	 */
	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {

		String authHeader = request.getHeader("Authorization");

		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			filterChain.doFilter(request, response);
			return;
		}

		String jwt = authHeader.substring(7);

		if (blacklistedTokenRepository.existsByToken(jwt)) {
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			response.setContentType("text/plain");
			response.getWriter().write("Token has been invalidated via logout.");
			return;
		}

		String email = jwtService.extractUsername(jwt);

		if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
			UserDetails userDetails = userDetailsService.loadUserByUsername(email);

			if (jwtService.isTokenValid(jwt, userDetails.getUsername())) {
				UsernamePasswordAuthenticationToken authentication = 
						new UsernamePasswordAuthenticationToken(
								userDetails,
								null,
								userDetails.getAuthorities()
						);

				SecurityContextHolder.getContext().setAuthentication(authentication);
			}
		}

		filterChain.doFilter(request, response);
	}

}