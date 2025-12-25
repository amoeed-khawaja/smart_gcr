package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.LinkType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * UC-R2: Response for risk links.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskLinkResponse {
    private Long id;
    private Long riskId;
    private LinkType linkType;
    private Long controlId;
    private String controlCode;
    private String controlName;
    private Long standardId;
    private String standardName;
    private String assetReference;
    private String entityReference;
    private String description;
    private String relationshipType;
}

