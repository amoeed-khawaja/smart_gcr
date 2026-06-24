package com.smartgrc.backend.app.project.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * UC-J1: GRC Projects - Improvement initiatives linked to risks/controls/findings
 */
@Entity
@Table(name = "projects")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Project extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String code; // e.g., "PROJ-001"

    @Column(nullable = false, length = 255)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ProjectStatus status = ProjectStatus.PLANNING;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private ProjectPriority priority = ProjectPriority.MEDIUM;

    // UC-J1: Owner (required)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(name = "start_date")
    private LocalDate startDate;

    // UC-J1: Due date (required)
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "completion_date")
    private LocalDate completionDate;

    @Column(name = "budget")
    private Double budget;

    @Column(name = "actual_cost")
    private Double actualCost;

    @Column(name = "progress_percentage")
    private Integer progressPercentage = 0;

    @Column(name = "business_unit", length = 255)
    private String businessUnit;

    @Column(name = "sponsor", length = 255)
    private String sponsor;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "is_template")
    private Boolean isTemplate = false;

    @Column(name = "template_name", length = 255)
    private String templateName;

    // UC-J1: Links to risks, controls, findings, etc.
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ProjectLink> links = new ArrayList<>();

    // UC-J2: Tasks and milestones
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ProjectTask> tasks = new ArrayList<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Milestone> milestones = new ArrayList<>();
}

