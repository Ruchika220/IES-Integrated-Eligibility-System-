package com.ies.application_service.entity;

import java.time.LocalDate;

import com.ies.application_service.enums.Gender;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity representing child details associated with an application[cite: 31].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Entity
@Table(name = "kid_details")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KidDetails {

    /** The unique identifier of the kid record[cite: 31]. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The identifier of the associated application[cite: 31]. */
    @Column(name = "application_id", nullable = false)
    private Long applicationId;

    /** The name of the child[cite: 31]. */
    @Column(nullable = false)
    private String childName;

    /** The gender of the child[cite: 31]. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;

    /** The date of birth of the child[cite: 31]. */
    @Column(nullable = false)
    private LocalDate dateOfBirth;

    /** The age of the child[cite: 31]. */
    @Column(nullable =false)
    private Integer age;

    /** The Aadhaar number of the child[cite: 31]. */
    @Column(nullable = false)
    private String aadhaarNumber;

}