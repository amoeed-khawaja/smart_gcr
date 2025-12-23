package com.smartgrc.backend.app.policy.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Instant;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PolicyDTO {
    private Long id;
    private String code;
    private String title;
    private String description;
    // category info
    private Long categoryId;
    private String categoryName;
    // status info
    private String status;                 // DRAFT, ACTIVE, RETIRED
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private Boolean active;
    private Integer currentVersionNumber;
    private Instant createdAt;
    private Instant updatedAt;
}

