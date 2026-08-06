package com.ies.auth_service.repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.ies.auth_service.entity.PasswordResetToken;
import com.ies.auth_service.entity.User;

/**
 * Data access repository layer handling lifecycle persistence tasks for the {@link PasswordResetToken} entity.
 * <p>
 * Connects recovery workflow interactions to database operations, facilitating token lookups 
 * and cleanup tasks for specific users or expired time ranges.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 26]
 */
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, UUID> {

	/**
	 * Locates a password recovery token tracking record matching the explicit random token value.
	 *
	 * @param token the safe validation lookup token string provided by the user client
	 * @return an {@link Optional} container wrapping the matching {@link PasswordResetToken} record if located[cite: 26]
	 */
	Optional<PasswordResetToken> findByToken(String token);

	/**
	 * Purges existing password recovery records associated with the specified user.
	 * <p>
	 * Commonly executed prior to mapping a new recovery task to clean up old, unconsumed tokens.
	 * </p>
	 *
	 * @param user the targeted {@link User} entity reference to clear records for[cite: 26]
	 */
	void deleteByUser(User user);

	/**
	 * Performs a bulk modification delete query to purge obsolete or expired password recovery 
	 * token records whose chronological limits are past the provided parameter.
	 * <p>
	 * <b>Note:</b> This routine requires an active write transaction context block and 
	 * uses an explicit custom JPQL modification declaration.
	 * </p>
	 *
	 * @param now the reference date-time baseline used to evaluate candidate expiration records[cite: 26]
	 */
	@Modifying
	@Transactional
	@Query("DELETE FROM PasswordResetToken p WHERE p.expiryDate <= :now")
	void deleteExpiredResetTokens(@Param("now") LocalDateTime now);

}