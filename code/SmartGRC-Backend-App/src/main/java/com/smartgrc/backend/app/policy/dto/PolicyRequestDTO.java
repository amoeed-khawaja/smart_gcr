package com.smartgrc.backend.app.policy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PolicyRequestDTO {

    @NotBlank(message = "Policy code is required")
    @Size(max = 100, message = "Code must be at most 100 characters")
    private String code;

    @NotBlank(message = "Policy title is required")
    @Size(max = 255, message = "Title must be at most 255 characters")
    private String title;

    @Size(max = 2000, message = "Description must be at most 2000 characters")
    private String description;

    private Long categoryId;      // optional for now
    private Long ownerId;         // optional for now

    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;

    private Set<Long> riskIds;
    private Set<Long> complianceRequirementIds;

    /**
     * Optional status string (DRAFT, APPROVED, etc.).
     * If null → default handled in PolicyService.
     */
    private String status;
}
