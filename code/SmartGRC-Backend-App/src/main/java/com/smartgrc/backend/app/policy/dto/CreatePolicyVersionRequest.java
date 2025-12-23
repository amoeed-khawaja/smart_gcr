package com.smartgrc.backend.app.policy.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatePolicyVersionRequest {
    private String content;
    private String changeSummary;
    private String createdByUsername;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
}
