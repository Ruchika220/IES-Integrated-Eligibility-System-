package com.ies.plan_service.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.ies.plan_service.enums.PlanFrequency;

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
 * Persistent JPA entity mapping welfare benefit plan configurations to the database table {@code plans}.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Entity
@Table(name = "plans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Plan {

    /**
     * The unique database primary key identifier for the plan record.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The unique name of the welfare plan.
     */
    @Column(nullable = false, unique = true)
    private String planName;

    /**
     * The category classification group for the plan.
     */
    @Column(nullable = false)
    private String planCategory;

    /**
     * Detailed description outlining plan coverage, benefits, and rules.
     */
    @Column(length = 1000)
    private String description;

    /**
     * The financial benefit amount provided by the plan.
     */
    @Column(nullable = false)
    private BigDecimal benefitAmount;

    /**
     * Minimum age requirement for applicant eligibility.
     */
    private Integer minAge;

    /**
     * Maximum age requirement for applicant eligibility.
     */
    private Integer maxAge;

    /**
     * Maximum annual income limit threshold for qualification.
     */
    private BigDecimal incomeLimit;

    /**
     * Flag indicating if employment is mandatory for plan eligibility.
     */
    private Boolean employmentRequired;

    /**
     * Maximum number of dependent children permitted under the plan.
     */
    private Integer maxChildren;
    
    /**
     * The frequency of the plan (e.g., MONTHLY or ONCE).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PlanFrequency frequency;

    /**
     * Operational flag indicating whether the plan is currently active.
     */
    @Column(nullable = false)
    private Boolean active;

    /**
     * Soft-deletion flag indicating whether the plan has been archived or removed.
     */
    @Column(nullable = false)
    private Boolean deleted;

    /**
     * Timestamp recording when the plan record was initially created.
     */
    private LocalDateTime createdAt;

    /**
     * Timestamp recording when the plan record was last updated.
     */
    private LocalDateTime updatedAt;

    /**
     * Lifecycle callback executed before initial database persistence to set defaults and timestamps.
     */
    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();

        if (active == null) {
            active = true;
        }

        if (deleted == null) {
            deleted = false;
        }
    }

    /**
     * Lifecycle callback executed before entity updates to refresh modification timestamps.
     */
    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}