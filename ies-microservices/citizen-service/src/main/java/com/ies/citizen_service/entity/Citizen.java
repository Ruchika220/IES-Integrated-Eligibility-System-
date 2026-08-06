package com.ies.citizen_service.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.ies.citizen_service.enums.Gender;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Persistent JPA entity mapping registered citizen records to the database table {@code citizens}[cite: 31].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Entity
@Table(name = "citizens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Citizen {

    /**
     * The unique database primary key identifier for the citizen record[cite: 31].
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The system-generated unique tracking number assigned to the citizen[cite: 31].
     */
    @Column(unique = true, nullable = false)
    private String citizenNumber;

    /**
     * The full legal name of the citizen[cite: 31].
     */
    @Column(nullable = false)
    private String fullName;

    /**
     * The electronic mail address associated with the citizen profile[cite: 31].
     */
    @Column(unique = true)
    private String email;

    /**
     * The 10-digit mobile phone number of the citizen[cite: 31].
     */
    @Column(nullable = false, unique = true)
    private String phoneNumber;

    /**
     * Flag indicating whether the citizen has active portal access privileges[cite: 31].
     */
    @Column(nullable = false)
    private Boolean portalAccess;

    /**
     * The date of birth of the citizen[cite: 31].
     */
    @Column(nullable = false)
    private LocalDate dob;

    /**
     * The gender classification of the citizen[cite: 31].
     */
    @Enumerated(EnumType.STRING)
    private Gender gender;

    /**
     * The unique government identification number associated with the citizen[cite: 31].
     */
    @Column(nullable = false, unique = true)
    private String aadhaarNumber;

    /**
     * The unique account UUID linked to this citizen profile[cite: 31].
     */
    @Column(unique = true)
    private UUID userId;

    /**
     * Residential street address line[cite: 31].
     */
    private String address;

    /**
     * City of residence[cite: 31].
     */
    private String city;

    /**
     * State or province of residence[cite: 31].
     */
    private String state;

    /**
     * Postal pin code of the residence[cite: 31].
     */
    private String pincode;

    /**
     * The unique user identifier (UUID) of the creator or case worker who registered this profile[cite: 31].
     */
    @Column
    private UUID createdBy;

    /**
     * Timestamp recording when the citizen record was created[cite: 31].
     */
    private LocalDateTime createdAt;

    /**
     * Timestamp recording when the citizen record was last modified[cite: 31].
     */
    private LocalDateTime updatedAt;

    /**
     * Lifecycle callback executed before initial database insertion to stamp creation timestamps[cite: 31].
     */
    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /**
     * Lifecycle callback executed before entity modifications to update modification timestamps[cite: 31].
     */
    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}