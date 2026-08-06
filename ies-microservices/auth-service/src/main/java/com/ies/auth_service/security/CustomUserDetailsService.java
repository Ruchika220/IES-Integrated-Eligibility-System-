package com.ies.auth_service.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.ies.auth_service.repository.UserRepository;

import lombok.RequiredArgsConstructor;

/**
 * Custom implementation of Spring Security's core {@link UserDetailsService} interface.
 * <p>
 * Bridges the security framework context with the primary identity persistence tier by 
 * mapping unique login emails to fully functional {@link UserDetails} principal instances.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 28]
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

	/**
	 * Data access repository providing CRUD and query logic for User entities.
	 */
	private final UserRepository userRepository;

	/**
	 * Locates a persistent database record matching the provided identity string.
	 * <p>
	 * For this application architecture, the authentication credential identifier maps directly 
	 * to the user's registered primary email address.
	 * </p>
	 *
	 * @param username the target electronic mail address handle used to identify the user
	 * @return a fully populated {@link UserDetails} instance representing the authenticated principal
	 * @throws UsernameNotFoundException if no corresponding entry matches the provided identity query string[cite: 28]
	 */
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		return userRepository.findByEmail(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));
	}

}