package com.bank.bank_service.dto.response;

import com.bank.bank_service.enums.UpiStatus;

import lombok.Builder;
import lombok.Data;

/**
 * Data Transfer Object representing the response details of a UPI account registration[cite: 17].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
@Data
@Builder
public class UpiResponse {

    private String upiId;

    private String accountNumber;

    private String provider;

    private UpiStatus status;
}