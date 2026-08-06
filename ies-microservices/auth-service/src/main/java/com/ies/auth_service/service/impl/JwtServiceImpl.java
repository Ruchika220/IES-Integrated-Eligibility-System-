package com.ies.auth_service.service.impl;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ies.auth_service.entity.User;
import com.ies.auth_service.service.JwtService;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * Service implementation providing token generation, claim processing, 
 * and integrity validation capabilities powered by the jjwt engine library.
 *
 * @author IES Team
 * @version 1.0
 * @since 2026[cite: 32]
 */
@Service
public class JwtServiceImpl implements JwtService {

	@Value("${jwt.secret}")
	private String secret;

	@Value("${jwt.expiration}")
	private long expiration;
	
	/**
	 * Translates the environmental property secret configuration string into a secure HMAC cryptographic signing key.
	 *
	 * @return the HMAC cryptographic {@link SecretKey} specification instance
	 */
	private SecretKey getSigningKey() {
		return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
	}
	
	/**
	 * Extracts the specific chronological timestamp boundary indicating token expiration.
	 *
	 * @param token the cryptographically signed JWT string sequence
	 * @return the concrete historical point in time when the session expires[cite: 32]
	 */
	@Override
	public Date extractExpiration(String token) {
		return Jwts.parser()
				.verifyWith(getSigningKey())
				.build()
				.parseSignedClaims(token)
				.getPayload()
				.getExpiration();
	}
	
	/**
	 * Checks if the internal chronological expiration timestamp bound within the token is past the current system time.
	 *
	 * @param token the cryptographically signed JWT string sequence
	 * @return {@code true} if the current date is past the token's expiration horizon; {@code false} otherwise
	 */
	private boolean isTokenExpired(String token) {
		return extractExpiration(token).before(new Date());
	}
	
	/**
	 * Assembles, signs, and packages a compact URL-safe JWT string containing profile claims.
	 *
	 * @param user the domain model whose context details are mapped into token property keys
	 * @return a signed, secure JSON Web Token string[cite: 32]
	 */
	@Override
	public String generateToken(User user) {
		return Jwts.builder()
				.subject(user.getEmail())
				.claim("role", user.getRole().name())
				.claim("userId", user.getId().toString())
				.issuedAt(new Date())
				.expiration(new Date(System.currentTimeMillis() + expiration))
				.signWith(getSigningKey())
				.compact();
	}
	
	/**
	 * Extracts the core subject value (primary email handle) encrypted within the token claims.
	 *
	 * @param token the cryptographically signed JWT string sequence
	 * @return the subject username string embedded within the claims block[cite: 32]
	 */
	@Override
	public String extractUsername(String token) {
		return Jwts.parser()
				.verifyWith(getSigningKey())
				.build()
				.parseSignedClaims(token)
				.getPayload()
				.getSubject();
	}
	
	/**
	 * Evaluates structural token signature parameters and expiration chronologies.
	 *
	 * @param token the cryptographically signed JWT string sequence being evaluated
	 * @param email the identity tracking string to match against the token subject
	 * @return {@code true} if parameters are valid and the timeline remains open; {@code false} otherwise[cite: 32]
	 */
	@Override
	public boolean isTokenValid(String token, String email) {
		String username = extractUsername(token);
		return username.equals(email) && !isTokenExpired(token);
	}
	
	/**
	 * Decodes claims properties to locate the unique user internal registry index key.
	 *
	 * @param token the cryptographically signed JWT string sequence
	 * @return the primary key value matching the session principal context[cite: 32]
	 */
	@Override
	public UUID extractUserId(String token) {
		String id = Jwts.parser()
				.verifyWith(getSigningKey())
				.build()
				.parseSignedClaims(token)
				.getPayload()
				.get("userId", String.class);

		return UUID.fromString(id);
	}

}