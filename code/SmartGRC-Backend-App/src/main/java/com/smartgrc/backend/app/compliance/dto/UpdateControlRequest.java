package com.smartgrc.backend.app.compliance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateControlRequest {

    private String title;
    private String description;
    private Integer effectivenessScore;
    private LocalDate lastTestedDate;
}
