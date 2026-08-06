package com.ies.application_service.mapper;

import org.springframework.stereotype.Component;

import com.ies.application_service.dto.response.BankDetailsResponse;
import com.ies.application_service.entity.BankDetails;

/**
 * Mapper component for converting BankDetails entities to BankDetails responses[cite: 44].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Component
public class BankDetailsMapper {

    /**
     * Converts a BankDetails entity into a BankDetailsResponse[cite: 44].
     *
     * @param bank the bank details entity[cite: 44]
     * @return the mapped BankDetailsResponse[cite: 44]
     */
    public BankDetailsResponse toResponse(BankDetails bank) {

        return BankDetailsResponse.builder()
                .applicationId(bank.getApplicationId())
                .accountHolderName(bank.getAccountHolderName())
                .bankName(bank.getBankName())
                .accountNumber(bank.getAccountNumber())
                .ifscCode(bank.getIfscCode())
                .branchName(bank.getBranchName())
                .build();
    }

}