package com.ies.eligibility_service.dto.feign;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object carrying bank account and financial disbursement details 
 * fetched via OpenFeign.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankDetailsResponse {

    /**
     * The unique database primary key ID of the bank record.
     */
    private Long id;

    /**
     * The internal database ID of the linked application.
     */
    private Long applicationId;

    /**
     * The name of the account holder registered with the bank.
     */
    private String accountHolderName;

    /**
     * The name of the banking institution.
     */
    private String bankName;

    /**
     * The bank account number for benefit disbursements.
     */
    private String accountNumber;

    /**
     * The Indian Financial System Code (IFSC) branch identifier.
     */
    private String ifscCode;

    /**
     * The specific bank branch location name.
     */
    private String branchName;
}