package com.ies.report_service.dto.feign;

import com.ies.report_service.enums.EducationQualification;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EducationDetailsResponse {
    private Long applicationId;
    private EducationQualification highestQualification;
    private String universityName;
    private Integer passingYear;
    private Double percentage;
}