package com.ies.report_service.dto.feign;

import java.util.List;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PageResponse<T> {
    private List<T> content;
    private int totalElements;
    private int totalPages;
    private int number;
    private int size;
}