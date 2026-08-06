package com.ies.auth_service.entity;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.ies.auth_service.enums.AccountStatus;
import com.ies.auth_service.enums.Role;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
 * Core domain model representing user identities within the application ecosystem.
 * <p>
 * Implements Spring Security's {@link UserDetails} interface to integrate directly with
 * frameworks tracking principal authentication, authorization grants, and runtime account status flags.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 16]
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "users")
public class User implements UserDetails {

	private static final long serialVersionUID = 6855495595714588954L;

	/**
	 * The unique UUID primary key identifying the user account.
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	/**
	 * The display name or legal full name of the user.
	 */
	@Column(nullable = false, length = 100)
	private String name;

	/**
	 * The primary electronic email address, acting as the unique identity login handle.
	 */
	@Column(nullable = false, unique = true, length = 100)
	private String email;

	/**
	 * The securely cryptographically hashed password string.
	 */
	@Column(nullable = false)
	private String password;

	/**
	 * The primary contact telephone number string mapping to this record.
	 */
	@Column(nullable = false, length = 15)
	private String phoneNumber;

	/**
	 * The authorization tier assignment group (e.g., ADMIN, WORKER, CITIZEN).
	 */
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Role role;

	/**
	 * The structural account state lifecycle flag (e.g., ACTIVE, LOCKED, UNAPPROVED).
	 */
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private AccountStatus status;

	/**
	 * Counter capturing subsequent incorrect authorization challenge events.
	 */
	@Builder.Default
	@Column(name = "failed_attempts", nullable = false)
	private int failedAttempts = 0;

	/**
	 * Timestamp mapping when temporary account access suspensions were enacted.
	 */
	@Column(name = "lock_time")
	private LocalDateTime lockTime;

	/**
	 * System audit timestamp recording precisely when the database row was written.
	 */
	@CreationTimestamp
	private LocalDateTime createdAt;

	/**
	 * System audit timestamp tracking the latest operational rewrite of this row data.
	 */
	@UpdateTimestamp
	private LocalDateTime updatedAt;

	/**
	 * Returns the user identifier credential string used by Spring Security during authentication.
	 *
	 * @return the unique profile email address[cite: 16]
	 */
	@Override
	public String getUsername() {
		return email;
	}

	/**
	 * Returns the cryptographic credential verification hash matching this identity.
	 *
	 * @return the encoded password string[cite: 16]
	 */
	@Override
	public String getPassword() {
		return password;
	}

	/**
	 * Transmutes the assigned granular {@link Role} property into an active authorization 
	 * grant collection recognized by Spring Security expressions.
	 *
	 * @return a single-item collection containing the prefixed granted authority mapping[cite: 16]
	 */
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
	}

	/**
	 * Evaluates if the user account structure has passed a valid chronology horizon.
	 *
	 * @return always {@code true}, as chronological profile expiration is currently unmanaged[cite: 16]
	 */
	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	/**
	 * Indicates whether the user is locked or unlocked.
	 *
	 * @return always {@code true}[cite: 16]
	 */
	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	/**
	 * Validates if the corresponding user authentication password credentials have expired.
	 *
	 * @return always {@code true}, as tracking credential update intervals is currently unmanaged[cite: 16]
	 */
	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	/**
	 * Determines whether the user is allowed to authenticate based on their account status lifecycle.
	 *
	 * @return {@code true} only if the current configuration status evaluates explicitly to {@link AccountStatus#ACTIVE}[cite: 16]
	 */
	@Override
	public boolean isEnabled() {
		return status == AccountStatus.ACTIVE;
	}

}