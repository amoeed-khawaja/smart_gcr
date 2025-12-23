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
