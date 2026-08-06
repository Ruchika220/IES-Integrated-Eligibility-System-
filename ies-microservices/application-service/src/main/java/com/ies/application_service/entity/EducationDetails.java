package com.ies.application_service.entity;

import com.ies.application_service.enums.EducationQualification;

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
 * Entity representing education details associated with an application[cite: 28].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Entity
@Table(name = "education_details")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EducationDetails {

    /** The unique identifier of the education details record[cite: 28]. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The identifier of the associated application[cite: 28]. */
    @Column(name = "application_id", nullable = false, unique = true)
    private Long applicationId;

    /** The highest educational qualification achieved[cite: 28]. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EducationQualification highestQualification;

    /** The name of the university or institution[cite: 28]. */
    @Column(nullable = false)
    private String universityName;

    /** The year of passing[cite: 28]. */
    @Column(nullable = false)
    private Integer passingYear;

    /** The percentage secured[cite: 28]. */
    @Column(nullable = false)
    private Double percentage;

}