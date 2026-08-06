package com.ies.auth_service.service;

import java.util.Date;
import java.util.UUID;

import com.ies.auth_service.entity.User;

/**
 * Service utility interface provisioning token creation, claim decoding,
 * and validity window checks targeting cryptographic JSON Web Tokens (JWT).
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 32]
 */
public interface JwtService {

	/**
	 * Assembles, signs, and packages a compact URL-safe JWT string containing profile claims.
	 *
	 * @param user the domain model whose context details are mapped into token property keys
	 * @return a signed, secure JSON Web Token string[cite: 32]
	 */
	String generateToken(User user);

	/**
	 * Extracts the core subject value (primary email handle) encrypted within the token claims.
	 *
	 * @param token the cryptographically signed JWT string sequence
	 * @return the subject username string embedded within the claims block[cite: 32]
	 */
	String extractUsername(String token);

	/**
	 * Evaluates structural token signature parameters and expiration chronologies.
	 *
	 * @param token the cryptographically signed JWT string sequence being evaluated
	 * @param email the identity tracking string to match against the token subject
	 * @return {@code true} if parameters are valid and the timeline remains open; {@code false} otherwise[cite: 32]
	 */
	boolean isTokenValid(String token, String email);

	/**
	 * Decodes claims properties to locate the unique user internal registry index key.
	 *
	 * @param token the cryptographically signed JWT string sequence
	 * @return the primary key value matching the session principal context[cite: 32]
	 */
	UUID extractUserId(String token);

	/**
	 * Extracts the specific chronological timestamp boundary indicating token expiration.
	 *
	 * @param token the cryptographically signed JWT string sequence
	 * @return the concrete historical point in time when the session expires[cite: 32]
	 */
	Date extractExpiration(String token);

}