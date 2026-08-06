package com.ies.report_service.dto.feign;

import java.util.List;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ApplicationSummaryResponse {
    private ApplicationResponse application;
    private IncomeDetailsResponse income;
    private EducationDetailsResponse education;
    private FamilyDetailsResponse family;
    private List<KidDetailsResponse> kids;
    private BankDetailsResponse bank;
}