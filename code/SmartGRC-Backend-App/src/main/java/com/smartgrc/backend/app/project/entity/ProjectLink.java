package com.smartgrc.backend.app.project.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * UC-J1: Link projects to risks, controls, findings, etc.
 */
@Entity
@Table(name = "project_links")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectLink extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ProjectLinkType linkType; // RISK, CONTROL, FINDING, etc.

    // Polymorphic linking - ID of the linked entity
    @Column(name = "linked_entity_id", nullable = false)
    private Long linkedEntityId;

    @Column(name = "linked_entity_code", length = 100)
    private String linkedEntityCode; // Code for quick reference

    @Column(name = "linked_entity_title", length = 255)
    private String linkedEntityTitle; // Title for display

    @Column(columnDefinition = "TEXT")
    private String description; // How this project addresses the linked entity

    @Column(name = "relationship_type", length = 50)
    private String relationshipType; // e.g., "ADDRESSES", "IMPLEMENTS", "MITIGATES", "REMEDIATES"
}

