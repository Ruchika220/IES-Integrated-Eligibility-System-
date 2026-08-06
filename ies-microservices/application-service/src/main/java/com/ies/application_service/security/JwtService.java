package com.ies.application_service.security;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.UUID;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * Service component handling JSON Web Token (JWT) parsing, claim extraction, 
 * and token validation checks for the plan service.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    /**
     * Extracts the subject username from the provided JWT token.
     *
     * @param token the encoded JWT string
     * @return the subject username
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extracts the user role claim from the provided JWT token.
     *
     * @param token the encoded JWT string
     * @return the authorization role string
     */
    public String extractRole(String token) {
        return extractAllClaims(token).get("role", String.class);
    }

    /**
     * Extracts the user account UUID claim from the provided JWT token.
     *
     * @param token the encoded JWT string
     * @return the user UUID object
     */
    public UUID extractUserId(String token) {
        String userId = extractAllClaims(token).get("userId", String.class);
        return UUID.fromString(userId);
    }

    /**
     * Validates whether a JWT token is active and has not expired.
     *
     * @param token the encoded JWT string
     * @return true if the token is valid, false otherwise
     */
    public boolean isTokenValid(String token) {
        return !isTokenExpired(token);
    }

    /**
     * Checks if a JWT token has passed its expiration timestamp.
     *
     * @param token the encoded JWT string
     * @return true if expired, false otherwise
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Extracts the expiration date claim from a JWT token.
     *
     * @param token the encoded JWT string
     * @return the expiration {@link Date}
     */
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Generic helper method to extract a specific claim from a JWT token using a resolver function.
     *
     * @param token          the encoded JWT string
     * @param claimsResolver function mapping claims to the requested type
     * @param <T>            the return type of the claim
     * @return the extracted claim value
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Parses all claims contained within a signed JWT token payload.
     *
     * @param token the encoded JWT string
     * @return the decoded {@link Claims} object
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith((SecretKey) getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Generates the HMAC secret signing key from the configured application secret property.
     *
     * @return the cryptographic signing {@link Key}
     */
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }
}