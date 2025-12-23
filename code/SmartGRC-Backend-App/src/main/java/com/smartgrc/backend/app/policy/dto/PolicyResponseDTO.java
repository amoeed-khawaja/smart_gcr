package com.smartgrc.backend.app.policy.dto;

import com.smartgrc.backend.app.policy.entity.PolicyStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PolicyResponseDTO {

    private Long id;
    private String code;
    private String title;
    private String description;

    private Long categoryId;
    private String categoryName;

    private PolicyStatus status;
    private Integer currentVersionNumber;

    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;

    private Long ownerId;
    private String ownerName;

    private Set<Long> riskIds;
    private Set<Long> complianceRequirementIds;

    private Instant createdAt;
    private Instant updatedAt;
}
