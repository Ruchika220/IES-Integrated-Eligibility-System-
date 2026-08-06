package com.ies.report_service.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response DTO containing the generated report data.
 * <p>
 * Contains the list of report rows along with the total number of
 * applications matching the requested report filters.
 * </p>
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
public class ReportResponse {

    /**
     * List of report rows containing application and related report details.
     */
    private List<ReportRowResponse> rows;

    /**
     * Total number of applications matching the applied report filters.
     */
    private int totalCount;
}