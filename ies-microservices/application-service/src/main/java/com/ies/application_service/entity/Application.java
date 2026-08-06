package com.ies.application_service.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import com.ies.application_service.enums.ApplicationSource;
import com.ies.application_service.enums.ApplicationStatus;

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
 * Entity representing an application in the system[cite: 26].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Entity
@Table(name = "applications")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Application {

    /** The unique identifier of the application[cite: 26]. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The unique reference number of the application[cite: 26]. */
    @Column(name = "application_number", unique = true, nullable = false)
    private String applicationNumber;

    /** The identifier of the citizen who owns the application[cite: 26]. */
    @Column(name = "citizen_id", nullable = false)
    private Long citizenId;

    /** The identifier of the plan associated with the application[cite: 26]. */
    @Column(name = "plan_id", nullable = false)
    private Long planId;

    /** The current status of the application[cite: 26]. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status;

    /** The source from which the application was created[cite: 26]. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationSource source;

    /** The unique identifier of the user who created the application[cite: 26]. */
    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    /** The timestamp when the application was submitted[cite: 26]. */
    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    /** Remarks or notes regarding the application[cite: 26]. */
    @Column(length = 1000)
    private String remarks;

    /** The timestamp when the application record was created[cite: 26]. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** The timestamp when the application record was last updated[cite: 26]. */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /** Callback executed before the entity is persisted to set timestamps[cite: 26]. */
    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /** Callback executed before the entity is updated to refresh the update timestamp[cite: 26]. */
    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

}