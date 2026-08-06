package com.ies.application_service.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity representing bank details associated with an application[cite: 27].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Entity
@Table(name = "bank_details")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankDetails {

    /** The unique identifier of the bank details record[cite: 27]. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The identifier of the associated application[cite: 27]. */
    @Column(name = "application_id", nullable = false, unique = true)
    private Long applicationId;

    /** The name of the bank account holder[cite: 27]. */
    @Column(nullable = false)
    private String accountHolderName;

    /** The name of the bank[cite: 27]. */
    @Column(nullable = false)
    private String bankName;

    /** The bank account number[cite: 27]. */
    @Column(nullable = false)
    private String accountNumber;

    /** The IFSC code of the bank branch[cite: 27]. */
    @Column(nullable = false)
    private String ifscCode;

    /** The name of the bank branch[cite: 27]. */
    @Column(nullable = false)
    private String branchName;
}