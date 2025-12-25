package com.smartgrc.backend.app.control.dto;

import com.smartgrc.backend.app.control.entity.ControlEnums.ImplementationStatus;
import com.smartgrc.backend.app.control.entity.ControlEnums.ControlWorkflowStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Detailed response for a ControlImplementation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ControlImplementationResponse {

    private Long id;

    private Long controlId;
    private String controlCode;

    private String name;
    private String description;
    private String relatedAssets;

    private Long ownerId;
    private String ownerName;

    private ImplementationStatus status;
    
    // UC-C4: Workflow status for approval process
    private ControlWorkflowStatus workflowStatus;
    
    private String evidenceLinks;

    private Instant createdAt;
    private Instant updatedAt;
}
