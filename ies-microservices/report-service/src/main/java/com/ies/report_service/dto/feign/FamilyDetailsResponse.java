package com.ies.report_service.dto.feign;

import com.ies.report_service.enums.MaritalStatus;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FamilyDetailsResponse {
    private Long applicationId;
    private MaritalStatus maritalStatus;
    private String spouseName;
    private Integer numberOfChildren;
    private Integer familyMembers;
}