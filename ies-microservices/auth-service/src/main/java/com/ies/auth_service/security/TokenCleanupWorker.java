package com.ies.auth_service.security;

import java.time.LocalDateTime;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.ies.auth_service.repository.BlacklistedTokenRepository;
import com.ies.auth_service.repository.PasswordResetTokenRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Automated database maintenance task worker executing scheduled housekeeping tasks.
 * <p>
 * Runs asynchronously in the background to purge obsolete, expired tokens from both 
 * the security blacklist registry and the password recovery tracking databases, 
 * preventing data bloat and optimizing query lookup speeds.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 30]
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TokenCleanupWorker {

	/**
	 * Database transaction proxy interface managing blacklisted authorization tokens.
	 */
	private final BlacklistedTokenRepository blacklistedTokenRepository;

	/**
	 * Database transaction proxy interface tracking temporary recovery workflow targets.
	 */
	private final PasswordResetTokenRepository passwordResetTokenRepository;

	/**
	 * Periodic clean-up task triggered at a fixed rate of every 15 minutes (900,000 milliseconds).
	 * <p>
	 * Evaluates all stored entries against the current system time metric, drops references 
	 * where deadlines have passed, and logs performance metrics.
	 * </p>
	 */
	@Scheduled(fixedRate = 900000)
	public void purgeExpiredTokens() {
		LocalDateTime now = LocalDateTime.now();
		log.info("Starting scheduled token cleanup database maintenance at {}...", now);

		blacklistedTokenRepository.deleteExpiredTokens(now);
		passwordResetTokenRepository.deleteExpiredResetTokens(now);

		log.info("Database maintenance complete: Purged blacklisted JWTs and expired reset tokens.");
	}

}