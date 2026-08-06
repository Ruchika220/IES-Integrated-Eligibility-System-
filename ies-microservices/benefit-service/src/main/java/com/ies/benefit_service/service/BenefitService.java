package com.ies.benefit_service.service;

import java.util.List;

import com.ies.benefit_service.dto.BenefitResponse;
import com.ies.benefit_service.dto.BulkDisburseResponse;
import com.ies.benefit_service.dto.DisburseBenefitRequest;

/**
 * Service interface defining business operations for benefit disbursements.
 *
 * <p>
 * This service provides operations for disbursing benefits for approved
 * applications, retrieving benefit disbursement details, and processing
 * benefits that are due for disbursement.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface BenefitService {

    /**
     * Disburses a benefit for an approved application.
     *
     * <p>
     * The benefit disbursement is processed using the details provided in
     * the request and the authorization credentials of the authenticated user.
     * </p>
     *
     * @param request    the {@link DisburseBenefitRequest} containing the
     *                   benefit disbursement details
     * @param authHeader the authorization bearer token header
     * @return a {@link BenefitResponse} containing the disbursement response
     *         details
     */
    BenefitResponse disburseBenefit(
            DisburseBenefitRequest request,
            String authHeader);

    /**
     * Retrieves benefit disbursement details associated with an application.
     *
     * @param applicationNumber the application reference number
     * @return a {@link BenefitResponse} containing the benefit disbursement
     *         details
     */
    BenefitResponse getBenefitByApplicationNumber(
            String applicationNumber);

    /**
     * Disburses all benefits that are currently due for payment.
     *
     * <p>
     * This operation processes eligible benefits in bulk using the
     * authorization credentials provided in the request.
     * </p>
     *
     * @param authHeader the authorization bearer token header
     * @return a {@link BulkDisburseResponse} containing the results of the
     *         bulk benefit disbursement operation
     */
    BulkDisburseResponse disburseDueBenefits(
            String authHeader);
    
    /**
     * Retrieves all benefit transactions.
     *
     * @return a list of {@link BenefitResponse} containing all transactions
     */
    List<BenefitResponse> getAllBenefits();
}