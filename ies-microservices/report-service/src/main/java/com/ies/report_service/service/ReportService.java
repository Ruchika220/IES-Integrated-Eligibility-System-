package com.ies.report_service.service;

import java.util.List;

import com.ies.report_service.dto.ReportFilterRequest;
import com.ies.report_service.dto.ReportResponse;
import com.ies.report_service.dto.feign.PlanResponse;

/**
 * Service interface for generating application reports and retrieving
 * plan information required for report filtering.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface ReportService {

    /**
     * Generates an application report based on the provided filter criteria.
     *
     * @param filter report filtering criteria
     * @return generated report containing matching application records
     */
    ReportResponse generateReport(ReportFilterRequest filter);

    /**
     * Retrieves all plans available from the plan-service.
     *
     * @return list of available plans
     */
    List<PlanResponse> getAllPlans();
}