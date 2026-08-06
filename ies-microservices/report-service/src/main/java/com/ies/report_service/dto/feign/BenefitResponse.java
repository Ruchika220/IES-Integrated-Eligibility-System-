package com.ies.report_service.dto.feign;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.ies.report_service.enums.BenefitStatus;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BenefitResponse {
    private Long id;
    private Long applicationId;
    private Long citizenId;
    private Long planId;
    private BigDecimal benefitAmount;
    private String transactionReference;
    private BenefitStatus benefitStatus;
    private LocalDateTime sentAt;
    private LocalDateTime createdAt;
}