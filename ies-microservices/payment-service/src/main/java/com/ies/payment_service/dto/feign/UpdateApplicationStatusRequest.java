package com.ies.payment_service.dto.feign;

import com.ies.payment_service.enums.ApplicationStatus;
import lombok.*;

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

}