package com.smartgrc.backend.app.policy.entity;

import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Data
@Table(name = "policy_versions")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many versions belong to one policy
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "policy_id", nullable = false)
    private Policy policy;

    @Column(name = "version_number", nullable = false)
    private Integer versionNumber;

    @Column(name = "code", nullable = false, length = 100)
    private String code;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "description", length = 4000)
    private String description;

    @Column(name = "status", length = 50)
    private String status;

    @Column(name = "effective_from")
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    @Column(name = "active")
    private Boolean active;

    // UC-Y1: Enhanced version fields
    @Column(columnDefinition = "TEXT")
    private String content; // Policy content/body

    @Column(name = "attachment_paths", length = 2000)
    private String attachmentPaths; // Comma-separated attachment file paths

    @Column(name = "requires_acknowledgement")
    @Builder.Default
    private Boolean requiresAcknowledgement = false; // UC-Y1: Mandatory acknowledgement

    @Column(name = "acknowledgement_deadline_days")
    private Integer acknowledgementDeadlineDays; // UC-Y1: Days to acknowledge after publish

    @Column(name = "is_published")
    @Builder.Default
    private Boolean isPublished = false; // UC-Y1: Published to portal

    @Column(name = "published_at")
    private Instant publishedAt; // UC-Y1: When published

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "published_by_id")
    private User publishedBy; // UC-Y1: Who published

    @Column(name = "is_archived")
    @Builder.Default
    private Boolean isArchived = false; // UC-Y2: Archived old version

    @Column(name = "archived_at")
    private Instant archivedAt; // UC-Y2: When archived

    @Column(name = "is_retired")
    @Builder.Default
    private Boolean isRetired = false; // UC-Y1: Retired policy

    @Column(name = "retired_at")
    private Instant retiredAt; // UC-Y1: When retired

    @Column(name = "minor_change")
    @Builder.Default
    private Boolean minorChange = false; // UC-Y1: Minor change (may skip re-acknowledgement)

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    public PolicyVersion(Policy isPolicy, int i, String s, String s1, User adminUser) {
        this.policy = isPolicy;
        this.versionNumber = i;
        this.code = s;
        this.title = s1;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }
}
