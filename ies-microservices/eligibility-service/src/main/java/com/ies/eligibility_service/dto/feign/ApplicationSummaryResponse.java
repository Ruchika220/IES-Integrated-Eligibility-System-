package com.ies.eligibility_service.dto.feign;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object aggregating comprehensive application summary details 
 * including income, education, family, kids, and banking information.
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
public class ApplicationSummaryResponse {

    /**
     * The core application details response.
     */
    private ApplicationResponse application;

    /**
     * The income particulars associated with the application.
     */
    private IncomeDetailsResponse income;

    /**
     * The educational background details of the applicant.
     */
    private EducationDetailsResponse education;

    /**
     * The family background and dependent details of the applicant.
     */
    private FamilyDetailsResponse family;

    /**
     * A list of dependent children details associated with the application.
     */
    private List<KidDetailsResponse> kids;

    /**
     * The banking and disbursement account details linked to the application.
     */
    private BankDetailsResponse bank;
}