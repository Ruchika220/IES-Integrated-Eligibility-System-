package com.ies.report_service.dto.feign;

import java.math.BigDecimal;
import com.ies.report_service.enums.EligibilityStatus;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EligibilityResponse {
    private Long id;
    private Long applicationId;
    private String applicationNumber;
    private Long citizenId;
    private Long planId;
    private String planName;
    private EligibilityStatus status;
    private BigDecimal benefitAmount;
    private String denialReason;
}