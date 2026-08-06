package com.ies.auth_service.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Persistent entity representing a revoked or blacklisted JSON Web Token (JWT).
 * <p>
 * Used primarily during logout operations or token invalidation routines to prevent
 * malicious reuse of tokens before their natural cryptographic expiration.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 14]
 */
@Entity
@Table(name = "blacklisted_tokens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BlacklistedToken {

	/**
	 * The auto-incremented primary key identifier for the blacklist record.
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/**
	 * The full raw signature string of the blacklisted JWT.
	 * Allocated with a custom length capacity to accommodate typical JWT payloads.
	 */
	@Column(nullable = false, unique = true, length = 512)
	private String token;

	/**
	 * The original expiration timestamp extracted from the JWT claims.
	 * Records can be safely purged from storage once this point in time has passed.
	 */
	@Column(nullable = false)
	private LocalDateTime expiryDate;

}