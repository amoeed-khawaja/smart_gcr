package com.smartgrc.backend.app.control.entity;

public class ControlEnums {
    public enum ControlType {
        ADMINISTRATIVE,
        TECHNICAL,
        PHYSICAL
    }

    public enum ControlCategory {
        PREVENTIVE,
        DETECTIVE,
        CORRECTIVE
    }

    public enum EnforcementCategory {
        MANDATORY,
        ADDRESSABLE
    }

    public enum ControlStatus {
        DRAFT,
        ACTIVE,
        DEPRECATED
    }

    public enum ControlFrequency {
        CONTINUOUS,
        DAILY,
        WEEKLY,
        MONTHLY,
        QUARTERLY,
        ANNUAL,
        ON_DEMAND
    }

    public enum ImplementationStatus {
        PLANNED,
        IN_PROGRESS,
        IN_PLACE,
        RETIRED
    }

    // UC-C4: Workflow status for controls
    public enum ControlWorkflowStatus {
        DRAFT,
        PENDING_APPROVAL,
        APPROVED,
        REJECTED,
        CHANGES_REQUESTED,
        ACTIVE // Approved and active
    }
}
