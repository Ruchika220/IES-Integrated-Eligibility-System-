package com.ies.auth_service.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Persistent entity tracking secure temporary tokens issued for password recovery flows.
 * <p>
 * Maintains a strict one-to-one relationship back to a target {@link User} profile record
 * along with a defined time-to-live expiration property.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 15]
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "password_reset_tokens")
public class PasswordResetToken {

	/**
	 * Unique system identifier key for the password recovery tracking record.
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	/**
	 * The unique secure random string or token string delivered to the user out-of-band.
	 */
	@Column(nullable = false, unique = true)
	private String token;

	/**
	 * The user account associated with this single-use credential reset request.
	 */
	@OneToOne(targetEntity = User.class, fetch = FetchType.EAGER)
	@JoinColumn(nullable = false, name = "user_id")
	private User user;

	/**
	 * The absolute point in time after which this recovery token is no longer legitimate.
	 */
	@Column(nullable = false)
	private LocalDateTime expiryDate;

	/**
	 * Evaluates whether the recovery window for this specific token has elapsed.
	 *
	 * @return {@code true} if the current system time is past the recorded expiry data; 
	 *         {@code false} otherwise.[cite: 15]
	 */
	public boolean isExpired() {
		return LocalDateTime.now().isAfter(this.expiryDate);
	}

}