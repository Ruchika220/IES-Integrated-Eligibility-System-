package com.ies.benefit_service.security;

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

    /** Fixed system-account subject used to identify internally generated tokens. */
    private static final String SERVICE_SUBJECT = "benefit-service-scheduler";

    /** Fixed system-account UUID used to identify internally generated tokens. */
    private static final UUID SERVICE_USER_ID =
            UUID.fromString("00000000-0000-0000-0000-000000000000");

    /**
     * Generates a short-lived signed JWT representing this service's own
     * identity, for use on outgoing Feign calls made outside the context of
     * an incoming user request (e.g. from scheduled/background jobs).
     *
     * <p>
     * The token carries an {@code ADMIN} role claim so it satisfies the same
     * downstream authorization checks an admin-issued token would, and is
     * signed with the same shared {@code jwt.secret} used to validate
     * tokens on incoming requests.
     * </p>
     *
     * @param validityMillis how long, in milliseconds, the token should
     *                        remain valid
     * @return a signed JWT string (without the "Bearer " prefix)
     */
    public String generateServiceToken(long validityMillis) {

        Date now = new Date();
        Date expiry = new Date(now.getTime() + validityMillis);

        return Jwts.builder()
                .subject(SERVICE_SUBJECT)
                .claim("role", "ADMIN")
                .claim("userId", SERVICE_USER_ID.toString())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(getSigningKey())
                .compact();
    }
}