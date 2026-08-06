package com.ies.benefit_service.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.ies.benefit_service.enums.BenefitStatus;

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
 * Entity representing a benefit transaction record stored in the database.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Entity
@Table(name = "benefit_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BenefitTransaction {

    /** The unique primary key identifier for the benefit transaction.[cite: 6] */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The unique application identifier associated with the benefit.[cite: 6] */
    @Column(nullable = false)
    private Long applicationId;

    /** The unique application reference number string.[cite: 6] */
    @Column(nullable = false)
    private String applicationNumber;
    
    /** The identifier of the citizen receiving the benefit.[cite: 6] */
    @Column(nullable = false)
    private Long citizenId;

    /** The identifier of the benefit plan.[cite: 6] */
    @Column(nullable = false)
    private Long planId;

    /** The monetary amount of the benefit being disbursed.[cite: 6] */
    @Column(nullable = false)
    private BigDecimal benefitAmount;

    /** The unique transaction reference code.[cite: 6] */
    @Column(nullable = false, unique = true)
    private String transactionReference;

    /** The current status of the benefit disbursement.[cite: 6] */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BenefitStatus benefitStatus;

    /** The timestamp when the benefit was sent.[cite: 6] */
    private LocalDateTime sentAt;

    /** The timestamp when the record was created.[cite: 6] */
    private LocalDateTime createdAt;

    /** The timestamp when the record was last updated.[cite: 6] */
    private LocalDateTime updatedAt;

    /**
     * Lifecycle callback executed before persisting a new benefit transaction entity.
     * Sets creation and update timestamps and defaults the status to PENDING if null.[cite: 6]
     */
    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();

        if (benefitStatus == null) {
            benefitStatus = BenefitStatus.PENDING;
        }
    }

    /**
     * Lifecycle callback executed before updating an existing benefit transaction entity.
     * Updates the modification timestamp.[cite: 6]
     */
    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

}