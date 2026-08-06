package com.ies.application_service.entity;

import java.math.BigDecimal;

import com.ies.application_service.enums.EmploymentStatus;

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
 * Entity representing income details associated with an application[cite: 30].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Entity
@Table(name = "income_details")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IncomeDetails {

    /** The unique identifier of the income details record[cite: 30]. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The identifier of the associated application[cite: 30]. */
    @Column(name = "application_id", nullable = false, unique = true)
    private Long applicationId;

    /** The employment status of the applicant[cite: 30]. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EmploymentStatus employmentStatus;
    
    /** The monthly salary income[cite: 30]. */
    @Column(nullable = false)
    private BigDecimal monthlySalaryIncome;

    /** The monthly business income[cite: 30]. */
    @Column(nullable = false)
    private BigDecimal monthlyBusinessIncome;

    /** The monthly property income[cite: 30]. */
    @Column(nullable = false)
    private BigDecimal monthlyPropertyIncome;

    /** Any other monthly income[cite: 30]. */
    @Column(nullable = false)
    private BigDecimal monthlyOtherIncome;

    /** The total monthly income[cite: 30]. */
    @Column(nullable = false)
    private BigDecimal totalMonthlyIncome;

}