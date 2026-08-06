package com.ies.report_service.dto.feign;

import java.time.LocalDate;
import com.ies.report_service.enums.Gender;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class KidDetailsResponse {
    private Long id;
    private Long applicationId;
    private String childName;
    private Gender gender;
    private LocalDate dateOfBirth;
    private Integer age;
    private String aadhaarNumber;
}