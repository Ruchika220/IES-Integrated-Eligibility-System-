package com.ies.application_service.entity;

import com.ies.application_service.enums.MaritalStatus;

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
 * Entity representing family details associated with an application[cite: 29].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Entity
@Table(name = "family_details")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FamilyDetails {

    /** The unique identifier of the family details record[cite: 29]. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The identifier of the associated application[cite: 29]. */
    @Column(name = "application_id", nullable = false, unique = true)
    private Long applicationId;

    /** The marital status of the applicant[cite: 29]. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MaritalStatus maritalStatus;

    /** The name of the spouse, if applicable[cite: 29]. */
    @Column
    private String spouseName;

    /** The number of children[cite: 29]. */
    @Column
    private Integer numberOfChildren;

    /** The total number of family members[cite: 29]. */
    @Column(nullable = false)
    private Integer familyMembers;

}