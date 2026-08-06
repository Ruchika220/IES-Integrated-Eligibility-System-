package com.ies.application_service.service;

import com.ies.application_service.dto.request.BankDetailsRequest;
import com.ies.application_service.dto.response.BankDetailsResponse;

/**
 * Service interface for managing bank details associated with applications[cite: 57].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface BankDetailsService {

    /**
     * Adds bank details to an application[cite: 57].
     *
     * @param applicationNumber the application reference number[cite: 57]
     * @param request the bank details request payload[cite: 57]
     * @param token the security token[cite: 57]
     * @return the bank details response[cite: 57]
     */
    BankDetailsResponse addBankDetails(
            String applicationNumber,
            BankDetailsRequest request,
            String token);

    /**
     * Retrieves bank details for an application[cite: 57].
     *
     * @param applicationNumber the application reference number[cite: 57]
     * @param token the security token[cite: 57]
     * @return the bank details response[cite: 57]
     */
    BankDetailsResponse getBankDetails(
            String applicationNumber,
            String token);

    /**
     * Updates existing bank details for an application[cite: 57].
     *
     * @param applicationNumber the application reference number[cite: 57]
     * @param request the bank details request payload[cite: 57]
     * @param token the security token[cite: 57]
     * @return the updated bank details response[cite: 57]
     */
    BankDetailsResponse updateBankDetails(
            String applicationNumber,
            BankDetailsRequest request,
            String token);

}