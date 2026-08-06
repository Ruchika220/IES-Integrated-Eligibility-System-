package com.ies.benefit_service.dto.feign;

import java.util.List;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PageResponse<T> {
    private List<T> content;
    private int totalPages;
    private int totalElements;
    private int number;
}