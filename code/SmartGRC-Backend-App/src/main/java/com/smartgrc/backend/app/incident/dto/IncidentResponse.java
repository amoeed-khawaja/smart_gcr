package com.smartgrc.backend.app.incident.dto;

import com.smartgrc.backend.app.incident.entity.IncidentSeverity;
import com.smartgrc.backend.app.incident.entity.IncidentStatus;
import com.smartgrc.backend.app.incident.entity.IncidentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IncidentResponse {

    private Long id;

    private String title;
    private String description;

    private IncidentType type;
    private String impact;
    private IncidentSeverity severity;
    private IncidentStatus status;

    private LocalDateTime discoveredAt;
    private LocalDateTime resolvedAt;

    private Long incidentManagerId;
    private String incidentManagerUsername;

    private Long assigneeId;
    private String assigneeUsername;

    private Long reporterId;
    private String reporterUsername;

    private List<IncidentTaskSummary> tasks;

    // UC-I1: Enhanced fields
    private String affectedAssets;
    private String containmentActions;
    private Boolean requiresRegulatoryNotification;
    private LocalDateTime regulatoryNotificationDeadline;
    private Boolean regulatoryNotificationSent;
    private LocalDateTime regulatoryNotificationDate;
    private Boolean requiresSignOff;
    private Long signedOffById;
    private String signedOffByUsername;
    private LocalDateTime signedOffAt;
    private Boolean isFalsePositive;
    private Boolean isMajorIncident;
    private Boolean escalatedToManagement;
    private String priority;
    private LocalDateTime occurrenceDateTime;
    private String resolutionSummary;
    private String rootCause;
    private String postMortemSummary;

    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class IncidentTaskSummary {
        private Long id;
        private String title;
        private String status;
        private LocalDate dueDate;
        private Long assigneeId;
        private String assigneeUsername;
    }
}
