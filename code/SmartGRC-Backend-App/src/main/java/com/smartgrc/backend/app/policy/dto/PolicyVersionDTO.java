package com.smartgrc.backend.app.policy.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PolicyVersionDTO {
    private Long id;
    private Long policyId;
    private Integer versionNumber;

    private String code;
    private String title;
    private String description;
    private String status;

    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;

    private Boolean active;

    private Instant createdAt;
    private Instant updatedAt;
}
