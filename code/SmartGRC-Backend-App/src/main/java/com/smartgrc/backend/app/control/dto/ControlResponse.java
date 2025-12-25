package com.smartgrc.backend.app.control.dto;

import com.smartgrc.backend.app.control.entity.ControlEnums.ControlCategory;
import com.smartgrc.backend.app.control.entity.ControlEnums.ControlFrequency;
import com.smartgrc.backend.app.control.entity.ControlEnums.ControlStatus;
import com.smartgrc.backend.app.control.entity.ControlEnums.ControlType;
import com.smartgrc.backend.app.control.entity.ControlEnums.ControlWorkflowStatus;
import com.smartgrc.backend.app.control.entity.ControlEnums.EnforcementCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * Response DTO for Control, including mapping & implementation summaries.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ControlResponse {

    private Long id;

    private String code;
    private String name;
    private String description;

    private ControlType type;
    private ControlCategory category;
    private EnforcementCategory enforcement;
    private ControlStatus status;
    private ControlFrequency frequency;
    
    // UC-C4: Workflow status for approval process
    private ControlWorkflowStatus workflowStatus;

    private Long ownerId;
    private String ownerName;

    private Instant createdAt;
    private Instant updatedAt;

    private List<ControlMappingSummary> mappings;
    private List<ControlImplementationSummary> implementations;

    // ---- Nested summaries ----

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ControlMappingSummary {
        private Long id;
        private Long programId;
        private String programName;
        private Long standardRequirementId;
        private String standardName;
        private String requirementCode;
        private String requirementTitle;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ControlImplementationSummary {
        private Long id;
        private String name;
        private String status;     // ImplementationStatus.name()
        private String ownerName;
    }
}
