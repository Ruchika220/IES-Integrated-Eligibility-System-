package com.ies.eligibility_service.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.ies.eligibility_service.enums.EligibilityStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Persistent JPA entity mapping welfare benefit eligibility evaluation results 
 * to the database table {@code eligibility_results}.
 *
 * @author IES Team
 * @version 1.0.0
 */
@Entity
@Table(name = "eligibility_results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EligibilityResult {

    /**
     * The unique database primary key identifier for the eligibility result record.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The unique application ID associated with this eligibility evaluation.
     */
    @Column(nullable = false, unique = true)
    private Long applicationId;

    /**
     * The unique application tracking number string.
     */
    @Column(nullable = false, unique = true)
    private String applicationNumber;

    /**
     * The internal ID of the citizen evaluated.
     */
    @Column(nullable = false)
    private Long citizenId;

    /**
     * The internal ID of the welfare plan evaluated.
     */
    @Column(nullable = false)
    private Long planId;

    /**
     * The name of the welfare plan evaluated.
     */
    @Column(nullable = false)
    private String planName;

    /**
     * The final determination status of the eligibility evaluation.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EligibilityStatus status;

    /**
     * The approved financial benefit amount, if applicable.
     */
    private BigDecimal benefitAmount;

    /**
     * Detailed explanation outlining why the application was denied, if applicable.
     */
    @Column(length = 1000)
    private String denialReason;

    /**
     * Timestamp recording when the eligibility evaluation was processed.
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime processedAt;

    /**
     * Lifecycle callback executed before initial database persistence to set processing timestamps.
     */
    @PrePersist
    public void onCreate() {
        this.processedAt = LocalDateTime.now();
    }
}