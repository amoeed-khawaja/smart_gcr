package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.LinkType;
import lombok.Data;

/**
 * UC-R2: Request to link a risk to an entity (control, standard, asset, etc.).
 */
@Data
public class RiskLinkRequest {
    private LinkType linkType; // CONTROL, STANDARD, ASSET, POLICY, etc.
    private Long controlId; // If linking to a control
    private Long standardId; // If linking to a standard
    private String assetReference; // If linking to an asset (by reference)
    private String entityReference; // For other entity types
    private String description; // How this link relates to the risk
    private String relationshipType; // e.g., "AFFECTS", "MITIGATES", "REQUIRES", "RELATED_TO"
}

