package com.ies.report_service.dto.feign;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.ies.report_service.enums.PaymentMode;
import com.ies.report_service.enums.PaymentStatus;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentSummaryResponse {
    private String paymentReference;
    private String applicationNumber;
    private BigDecimal processingFee;
    private PaymentStatus paymentStatus;
    private PaymentMode paymentMethod;
    private String bankTransactionReference;
    private LocalDateTime paidAt;
}