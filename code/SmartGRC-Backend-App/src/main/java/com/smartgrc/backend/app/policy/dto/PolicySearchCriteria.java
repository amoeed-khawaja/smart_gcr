package com.smartgrc.backend.app.policy.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class PolicySearchCriteria {
    private String keyword;           // search across title/description/code
    private Long categoryId;
    private String status;            // ACTIVE, DRAFT, RETIRED
    private Boolean active;
    private LocalDate effectiveFromStart;
    private LocalDate effectiveFromEnd;
    private Integer page = 0;         // default page number
    private Integer size = 10;        // default size
    private String sortBy = "id";     // default sort field
    private String sortDirection = "DESC"; // ASC or DESC
}
