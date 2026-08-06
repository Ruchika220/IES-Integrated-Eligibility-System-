package com.ies.report_service.dto.feign;

import java.math.BigDecimal;
import com.ies.report_service.enums.EmploymentStatus;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class IncomeDetailsResponse {
    private Long applicationId;
    private EmploymentStatus employmentStatus;
    private BigDecimal monthlySalaryIncome;
    private BigDecimal monthlyBusinessIncome;
    private BigDecimal monthlyPropertyIncome;
    private BigDecimal monthlyOtherIncome;
    private BigDecimal totalMonthlyIncome;
}