package com.ies.report_service.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ies.report_service.dto.ReportFilterRequest;
import com.ies.report_service.dto.ReportResponse;
import com.ies.report_service.dto.feign.PlanResponse;
import com.ies.report_service.service.ReportService;

import lombok.RequiredArgsConstructor;

/**
 * REST controller for handling report generation and plan retrieval operations.
 *
 * <p>
 * Provides endpoints for generating reports based on specified filters and
 * retrieving available plans used for report-related operations.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    /**
     * Generates a report using the provided filter criteria.
     *
     * <p>
     * The filter request is passed to the report service, which processes the
     * criteria and generates the corresponding report data.
     * </p>
     *
     * @param filter the {@link ReportFilterRequest} containing report filter criteria
     * @return a {@link ResponseEntity} containing the generated {@link ReportResponse}
     */
    @PostMapping("/generate")
    public ResponseEntity<ReportResponse> generateReport(
            @RequestBody ReportFilterRequest filter) {

        return ResponseEntity.ok(
                reportService.generateReport(filter));
    }

    /**
     * Retrieves all plans available in the system.
     *
     * <p>
     * The plans are fetched through the report service and returned as a list
     * of {@link PlanResponse} objects.
     * </p>
     *
     * @return a {@link ResponseEntity} containing the list of available plans
     */
    @GetMapping("/plans")
    public ResponseEntity<List<PlanResponse>> getAllPlans() {

        return ResponseEntity.ok(
                reportService.getAllPlans());
    }
}