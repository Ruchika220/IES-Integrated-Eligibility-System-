package com.ies.auth_service.repository;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.ies.auth_service.entity.BlacklistedToken;

/**
 * Data access repository layer handling persistent operations for the {@link BlacklistedToken} entity.
 * <p>
 * Orchestrates verification routines checking revoked tokens and manages programmatic 
 * database clean-up sweeps.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 25]
 */
public interface BlacklistedTokenRepository extends JpaRepository<BlacklistedToken, Long> {

	/**
	 * Checks whether a specific JWT signature token string is present in the blacklist database.
	 *
	 * @param token the raw JWT signature string being evaluated
	 * @return {@code true} if the token exists within the database blacklist; {@code false} otherwise[cite: 25]
	 */
	boolean existsByToken(String token);

	/**
	 * Executes a bulk modification delete query removing all blacklisted token definitions 
	 * whose expiration boundaries are past the provided baseline time metric.
	 * <p>
	 * <b>Note:</b> This routine requires an active write transaction context block and 
	 * uses an explicit custom JPQL modification declaration.
	 * </p>
	 *
	 * @param now the baseline date-time cutoff point threshold used to evaluate expiration states[cite: 25]
	 */
	@Modifying
	@Transactional
	@Query("DELETE FROM BlacklistedToken b WHERE b.expiryDate <= :now")
	void deleteExpiredTokens(@Param("now") LocalDateTime now);

}