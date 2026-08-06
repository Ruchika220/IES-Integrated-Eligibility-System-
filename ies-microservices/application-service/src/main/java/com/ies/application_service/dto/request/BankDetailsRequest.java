package com.ies.application_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Data Transfer Object representing a request to add or update bank details[cite: 10].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Data
public class BankDetailsRequest {

    /** The name of the account holder[cite: 10]. */
    @NotBlank
    private String accountHolderName;

    /** The name of the bank[cite: 10]. */
    @NotBlank
    private String bankName;

    /** The bank account number[cite: 10]. */
    @NotBlank
    private String accountNumber;

    /** The IFSC code of the bank branch[cite: 10]. */
    @NotBlank
    private String ifscCode;

    /** The name of the bank branch[cite: 10]. */
    @NotBlank
    private String branchName;

}