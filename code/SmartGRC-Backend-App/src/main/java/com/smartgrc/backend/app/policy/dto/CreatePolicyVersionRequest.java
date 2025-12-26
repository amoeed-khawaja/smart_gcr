package com.smartgrc.backend.app.policy.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatePolicyVersionRequest {
    private String code;
    private String title;
    private String description;
    private String content;
    private String attachmentPaths;
    private String changeSummary;
    private String createdByUsername;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private Boolean requiresAcknowledgement;
    private Integer acknowledgementDeadlineDays;
    private Boolean minorChange;
}
