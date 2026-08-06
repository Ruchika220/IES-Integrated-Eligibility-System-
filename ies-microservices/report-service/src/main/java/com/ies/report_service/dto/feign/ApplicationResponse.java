package com.ies.report_service.dto.feign;

import java.time.LocalDateTime;

import com.ies.report_service.enums.ApplicationSource;
import com.ies.report_service.enums.ApplicationStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ApplicationResponse {
    private Long id;
    private String applicationNumber;
    private Long citizenId;
    private Long planId;
    private CitizenResponse citizen;
    private PlanResponse plan;
    private ApplicationStatus status;
    private ApplicationSource source;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}