package com.smartgrc.backend.app.project.dto;

import com.smartgrc.backend.app.project.entity.ProjectPriority;
import com.smartgrc.backend.app.project.entity.ProjectStatus;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class ProjectRequest {
    private String code;
    private String name;
    private String description;
    private ProjectStatus status;
    private ProjectPriority priority;
    private Long ownerId;
    private LocalDate startDate;
    private LocalDate dueDate;
    private Double budget;
    private String businessUnit;
    private String sponsor;
    private String notes;
    private Boolean isTemplate;
    private String templateName;
    private List<ProjectLinkRequest> links;
}

