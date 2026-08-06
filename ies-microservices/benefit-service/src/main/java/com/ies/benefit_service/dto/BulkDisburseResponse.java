package com.ies.benefit_service.dto;

import java.util.List;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BulkDisburseResponse {
    private List<String> disbursedApplicationNumbers;
    private List<String> skippedNotYetDueApplicationNumbers;
    private List<String> failedApplicationNumbers;
    private int totalDisbursed;
}