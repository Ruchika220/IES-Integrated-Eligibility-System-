package com.ies.eligibility_service.service.impl;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import com.ies.eligibility_service.dto.EligibilityRequest;
import com.ies.eligibility_service.dto.EligibilityResponse;
import com.ies.eligibility_service.dto.feign.ApplicationSummaryResponse;
import com.ies.eligibility_service.dto.feign.CitizenResponse;
import com.ies.eligibility_service.dto.feign.EmailRequest;
import com.ies.eligibility_service.dto.feign.PlanResponse;
import com.ies.eligibility_service.dto.feign.UpdateApplicationStatusRequest;
import com.ies.eligibility_service.entity.EligibilityResult;
import com.ies.eligibility_service.enums.ApplicationStatus;
import com.ies.eligibility_service.enums.EligibilityStatus;
import com.ies.eligibility_service.exception.DuplicateResourceException;
import com.ies.eligibility_service.exception.ResourceNotFoundException;
import com.ies.eligibility_service.feign.ApplicationFeignClient;
import com.ies.eligibility_service.feign.NotificationFeignClient;
import com.ies.eligibility_service.mapper.EligibilityMapper;
import com.ies.eligibility_service.repository.EligibilityResultRepository;
import com.ies.eligibility_service.service.EligibilityService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Enterprise service implementation of {@link EligibilityService} handling
 * welfare benefit eligibility rules evaluation, feign aggregation, status
 * updates, and email notifications.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EligibilityServiceImpl implements EligibilityService {

	private final EligibilityResultRepository eligibilityRepository;
	private final EligibilityMapper eligibilityMapper;
	private final ApplicationFeignClient applicationFeignClient;
	private final NotificationFeignClient notificationFeignClient;

	@Value("classpath:templates/eligibility-status.html")
	private Resource eligibilityStatusTemplate;

	/**
	 * {@inheritDoc}
	 */
	@Override
	public EligibilityResponse evaluate(EligibilityRequest request) {
		log.info("Request received to evaluate eligibility for application number: {}", request.getApplicationNumber());

		ApplicationSummaryResponse summary = applicationFeignClient
				.getApplicationSummary(request.getApplicationNumber(), request.getAuthorizationHeader());

		if (eligibilityRepository.existsByApplicationId(summary.getApplication().getId())) {
			log.warn("Evaluation failed. Application already evaluated with ID: {}", summary.getApplication().getId());
			throw new DuplicateResourceException("Application has already been evaluated.");
		}

		CitizenResponse citizen = summary.getApplication().getCitizen();
		PlanResponse plan = summary.getApplication().getPlan();

		int age = calculateAge(citizen.getDateOfBirth());
		log.debug("Calculated citizen age: {} years for DOB: {}", age, citizen.getDateOfBirth());

		boolean approved = true;
		List<String> denialReasons = new ArrayList<>();

		if (summary.getApplication().getStatus() != ApplicationStatus.PAYMENT_DONE) {
			approved = false;
			denialReasons.add("Payment is Incomplete.");
			log.debug("Payment validation failed: Application status is not PAYMENT_DONE. Current: {}",
					summary.getApplication().getStatus());
		}

		// -------------------- AGE VALIDATION --------------------

		if (plan.getMinAge() != null && age < plan.getMinAge()) {
			approved = false;
			denialReasons.add("Minimum age requirement not met.");
			log.debug("Age validation failed: Age {} is less than minimum required {}", age, plan.getMinAge());
		}

		if (plan.getMaxAge() != null && age > plan.getMaxAge()) {
			approved = false;
			denialReasons.add("Maximum age exceeded.");
			log.debug("Age validation failed: Age {} exceeds maximum allowed {}", age, plan.getMaxAge());
		}

		// -------------------- INCOME VALIDATION --------------------

		if (summary.getIncome() != null && summary.getIncome().getTotalMonthlyIncome() != null
				&& plan.getIncomeLimit() != null) {

			if (summary.getIncome().getTotalMonthlyIncome().compareTo(plan.getIncomeLimit()) > 0) {
				approved = false;
				denialReasons.add("Monthly income exceeds plan limit of ₹" + plan.getIncomeLimit());
				log.debug("Income validation failed: Total monthly income {} exceeds limit {}",
						summary.getIncome().getTotalMonthlyIncome(), plan.getIncomeLimit());
			}
		}

		// -------------------- EMPLOYMENT VALIDATION --------------------

		if (Boolean.TRUE.equals(plan.getEmploymentRequired()) && summary.getIncome() != null
				&& summary.getIncome().getEmploymentStatus() != null) {

			if (!summary.getIncome().getEmploymentStatus().name().equalsIgnoreCase("EMPLOYED")) {
				approved = false;
				denialReasons.add("Employment is required for this plan.");
				log.debug("Employment validation failed: Required employment status not matched. Current: {}",
						summary.getIncome().getEmploymentStatus());
			}
		}

		// -------------------- CHILDREN VALIDATION --------------------

		if (plan.getMaxChildren() != null && summary.getFamily() != null
				&& summary.getFamily().getNumberOfChildren() != null) {

			if (summary.getFamily().getNumberOfChildren() > plan.getMaxChildren()) {
				approved = false;
				denialReasons.add("Number of children exceeds plan limit.");
				log.debug("Children validation failed: Child count {} exceeds max limit {}",
						summary.getFamily().getNumberOfChildren(), plan.getMaxChildren());
			}
		}

		EligibilityResult result = EligibilityResult.builder().applicationId(summary.getApplication().getId())
				.applicationNumber(summary.getApplication().getApplicationNumber())
				.citizenId(summary.getApplication().getCitizenId()).planId(plan.getId()).planName(plan.getPlanName())
				.status(approved ? EligibilityStatus.APPROVED : EligibilityStatus.DENIED)
				.benefitAmount(approved ? plan.getBenefitAmount() : null)
				.denialReason(approved ? null : String.join(", ", denialReasons)).build();

		EligibilityResult savedResult = eligibilityRepository.save(result);
		log.info("Saved eligibility result ID: {} with status: {}", savedResult.getId(), savedResult.getStatus());

		UpdateApplicationStatusRequest statusRequest = UpdateApplicationStatusRequest.builder()
				.status(approved ? ApplicationStatus.APPROVED : ApplicationStatus.REJECTED)
				.remarks(approved ? "Eligibility approved." : String.join(", ", denialReasons)).build();

		applicationFeignClient.updateApplicationStatus(summary.getApplication().getApplicationNumber(), statusRequest,
				request.getAuthorizationHeader());
		log.info("Updated application status to {} for application number: {}", statusRequest.getStatus(),
				summary.getApplication().getApplicationNumber());

		// -------------------- EMAIL NOTIFICATION --------------------

		try {
			String citizenEmail = citizen.getEmail();

			if (citizenEmail != null && !citizenEmail.isBlank()) {
				String appNumber = summary.getApplication().getApplicationNumber();
				String statusText = approved ? "APPROVED" : "REJECTED";
				String statusStyle = approved ? "color: #28a745; font-weight: bold;"
						: "color: #dc3545; font-weight: bold;";

				StringBuilder details = new StringBuilder();

				if (approved) {
					details.append("<p>Congratulations! Your application for <strong>").append(plan.getPlanName())
							.append("</strong> has been approved.</p>").append("<p>Approved Benefit Amount: <strong>₹")
							.append(plan.getBenefitAmount()).append("</strong></p>");
				} else {
					details.append("<p>We regret to inform you that your application for <strong>")
							.append(plan.getPlanName()).append("</strong> has been rejected.</p>")
							.append("<p><strong>Reason(s):</strong> ").append(String.join(", ", denialReasons))
							.append("</p>");
				}

				String emailBody = readTemplate(eligibilityStatusTemplate).replace("{{name}}", citizen.getFullName())
						.replace("{{applicationNumber}}", appNumber).replace("{{statusText}}", statusText)
						.replace("{{statusStyle}}", statusStyle).replace("{{details}}", details.toString());

				notificationFeignClient.sendEmail(EmailRequest.builder().to(citizenEmail)
						.subject("IES Application " + statusText + " - " + appNumber).body(emailBody).build());

				log.info("Email notification successfully dispatched to citizen: {}", citizenEmail);
			}
		} catch (Exception e) {
			log.error("Failed to send email notification for application number: {}. Error: {}",
					summary.getApplication().getApplicationNumber(), e.getMessage(), e);
		}

		return eligibilityMapper.toResponse(savedResult);
	}

	private int calculateAge(LocalDate dob) {
		return Period.between(dob, LocalDate.now()).getYears();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public EligibilityResponse getResult(Long applicationId) {
		log.info("Fetching eligibility result by application ID: {}", applicationId);

		EligibilityResult result = eligibilityRepository.findByApplicationId(applicationId).orElseThrow(() -> {
			log.warn("Eligibility result not found for application ID: {}", applicationId);
			return new ResourceNotFoundException("Eligibility result not found.");
		});

		return eligibilityMapper.toResponse(result);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public EligibilityResponse getResult(String applicationNumber) {
		log.info("Fetching eligibility result by application number: {}", applicationNumber);

		EligibilityResult result = eligibilityRepository.findByApplicationNumber(applicationNumber).orElseThrow(() -> {
			log.warn("Eligibility result not found for application number: {}", applicationNumber);
			return new ResourceNotFoundException("Eligibility result not found.");
		});

		return eligibilityMapper.toResponse(result);
	}

	private String readTemplate(Resource resource) {
		try (java.io.InputStream inputStream = resource.getInputStream()) {
			return new String(inputStream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
		} catch (java.io.IOException e) {
			log.error("Failed to read email template file from resource path: {}", resource.getDescription(), e);
			throw new ResourceNotFoundException("Failed to read email template from system storage");
		}
	}
}