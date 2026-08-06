package com.ies.application_service.dto.response;

import lombok.Builder;
import lombok.Data;

/**
 * Data Transfer Object representing bank details response[cite: 21].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Data
@Builder
public class BankDetailsResponse {

    /** The identifier of the associated application[cite: 21]. */
    private Long applicationId;

    /** The name of the account holder[cite: 21]. */
    private String accountHolderName;

    /** The name of the bank[cite: 21]. */
    private String bankName;

    /** The bank account number[cite: 21]. */
    private String accountNumber;

    /** The IFSC code of the bank branch[cite: 21]. */
    private String ifscCode;

    /** The name of the bank branch[cite: 21]. */
    private String branchName;

}