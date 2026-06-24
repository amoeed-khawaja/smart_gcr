package com.smartgrc.backend.app.project.dto;

import com.smartgrc.backend.app.project.entity.ProjectPriority;
import com.smartgrc.backend.app.project.entity.ProjectStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectResponse {
    private Long id;
    private String code;
    private String name;
    private String description;
    private ProjectStatus status;
    private ProjectPriority priority;
    private Long ownerId;
    private String ownerUsername;
    private LocalDate startDate;
    private LocalDate dueDate;
    private LocalDate completionDate;
    private Double budget;
    private Double actualCost;
    private Integer progressPercentage;
    private String businessUnit;
    private String sponsor;
    private String notes;
    private Boolean isTemplate;
    private String templateName;
    private List<ProjectLinkResponse> links;
    private List<ProjectTaskResponse> tasks;
    private List<MilestoneResponse> milestones;
    private Instant createdAt;
    private Instant updatedAt;
}

