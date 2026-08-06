package com.ies.auth_service.repository;

import java.util.Optional;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ies.auth_service.entity.User;
import java.util.List;
import com.ies.auth_service.enums.Role;


/**
 * Core persistence repository layer mapping database transactions targeting the primary {@link User} entity registry.
 * <p>
 * Serves as the central data indexing proxy used during security credential evaluation checks, 
 * identity validations, and client registration workflows.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 27]
 */
public interface UserRepository extends JpaRepository<User, UUID> {
	// ... inside the interface, add:

		/**
		 * Retrieves all user profile records matching the specified authorization role.
		 *
		 * @param role the target {@link Role} to filter user accounts by
		 * @return a list of {@link User} entities matching the given role
		 */
		List<User> findAllByRole(Role role);
	/**
	 * Locates an active user profile entity associated with the specific lookup email string address.
	 *
	 * @param email the unique electronic mail reference key used to identify the record
	 * @return an {@link Optional} entity container wrapping the matching {@link User} instance if located[cite: 27]
	 */
	Optional<User> findByEmail(String email);

	/**
	 * Determines whether an entry already exists in the database matching the provided email address string.
	 * <p>
	 * Primarily utilized as a unique structural validation gate during user profile registration.
	 * </p>
	 *
	 * @param email the target email string identity metric being analyzed
	 * @return {@code true} if the email is already assigned to a record; {@code false} otherwise[cite: 27]
	 */
	boolean existsByEmail(String email);

}