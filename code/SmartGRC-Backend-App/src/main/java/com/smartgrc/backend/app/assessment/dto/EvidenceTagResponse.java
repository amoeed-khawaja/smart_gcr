package com.smartgrc.backend.app.assessment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * UC-M3: Response for evidence tag.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EvidenceTagResponse {
    private Long id;
    private String name;
    private String description;
    private String color;
}

