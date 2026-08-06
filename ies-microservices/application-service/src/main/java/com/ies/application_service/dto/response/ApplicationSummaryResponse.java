package com.ies.application_service.dto.response;

import java.util.List;

import lombok.Builder;
import lombok.Data;

/**
 * Data Transfer Object representing a comprehensive summary of an
 * application[cite: 20].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Data
@Builder
public class ApplicationSummaryResponse {

	/** The base application response details[cite: 20]. */
	private ApplicationResponse application;

	/** The income details associated with the application[cite: 20]. */
	private IncomeDetailsResponse income;

	/** The education details associated with the application[cite: 20]. */
	private EducationDetailsResponse education;

	/** The family details associated with the application[cite: 20]. */
	private FamilyDetailsResponse family;

	/** The list of children details associated with the application[cite: 20]. */
	private List<KidDetailsResponse> kids;

	/** The bank details associated with the application[cite: 20]. */
	private BankDetailsResponse bank;

}