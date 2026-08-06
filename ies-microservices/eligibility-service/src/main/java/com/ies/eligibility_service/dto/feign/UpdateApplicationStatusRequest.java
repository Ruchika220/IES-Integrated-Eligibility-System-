package com.ies.eligibility_service.dto.feign;

import com.ies.eligibility_service.enums.ApplicationStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object for updating application status information via Feign clients.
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
public class UpdateApplicationStatusRequest {

    /** The new application status to set. */
    private ApplicationStatus status;
    
    /** Update Remark */
    private String remarks;

}