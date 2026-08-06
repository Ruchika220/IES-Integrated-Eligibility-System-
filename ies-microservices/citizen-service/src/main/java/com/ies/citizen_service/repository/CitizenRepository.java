package com.ies.citizen_service.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ies.citizen_service.entity.Citizen;

/**
 * Spring Data JPA repository for performing database operations on {@link Citizen} entities[cite: 37].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface CitizenRepository extends JpaRepository<Citizen, Long> {

    /**
     * Finds a citizen record by their unique tracking citizen number[cite: 37].
     *
     * @param citizenNumber the system-assigned registration tracking number
     * @return an {@link Optional} containing the citizen if found
     */
    Optional<Citizen> findByCitizenNumber(String citizenNumber);

    /**
     * Finds a citizen record by their electronic mail address[cite: 37].
     *
     * @param email the email address
     * @return an {@link Optional} containing the citizen if found
     */
    Optional<Citizen> findByEmail(String email);

    /**
     * Finds a citizen record by their mobile phone number[cite: 37].
     *
     * @param phoneNumber the mobile phone number
     * @return an {@link Optional} containing the citizen if found
     */
    Optional<Citizen> findByPhoneNumber(String phoneNumber);

    /**
     * Finds a citizen record by their government identification number[cite: 37].
     *
     * @param aadhaarNumber the unique government identification number
     * @return an {@link Optional} containing the citizen if found
     */
    Optional<Citizen> findByAadhaarNumber(String aadhaarNumber);

    /**
     * Finds a citizen record by their linked user account UUID[cite: 37].
     *
     * @param userId the user account UUID
     * @return an {@link Optional} containing the citizen if found
     */
    Optional<Citizen> findByUserId(UUID userId);

    /**
     * Checks if a citizen record exists with the specified email address[cite: 37].
     *
     * @param email the email address to check
     * @return true if the email exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Checks if a citizen record exists with the specified phone number[cite: 37].
     *
     * @param phoneNumber the phone number to check
     * @return true if the phone number exists, false otherwise
     */
    boolean existsByPhoneNumber(String phoneNumber);

    /**
     * Checks if a citizen record exists with the specified government identification number[cite: 37].
     *
     * @param aadhaarNumber the identification number to check
     * @return true if the number exists, false otherwise
     */
    boolean existsByAadhaarNumber(String aadhaarNumber);
}