package com.smartgrc.backend.app.policy.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * UC-Y2: Tracks differences between policy versions.
 */
@Entity
@Table(name = "version_diffs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VersionDiff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "from_version_id", nullable = false)
    private PolicyVersion fromVersion; // Previous version

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "to_version_id", nullable = false)
    private PolicyVersion toVersion; // New version

    @Column(columnDefinition = "TEXT")
    private String diffContent; // UC-Y2: Diff content (JSON, HTML, or text format)

    @Column(name = "diff_type", length = 50)
    private String diffType; // TEXT_DIFF, HTML_DIFF, JSON_DIFF

    @Column(name = "change_summary", length = 1000)
    private String changeSummary; // UC-Y2: Summary of changes

    @Column(name = "created_at")
    private Instant createdAt;

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
    }
}

