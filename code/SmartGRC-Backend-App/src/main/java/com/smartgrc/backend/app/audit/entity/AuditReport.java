package com.smartgrc.backend.app.audit.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * UC-U5: Audit report for summaries and evidence.
 */
@Entity
@Table(name = "audit_reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditReport extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "audit_id", nullable = false)
    private Audit audit;

    @Column(nullable = false, length = 200)
    private String name; // Report name

    @Enumerated(EnumType.STRING)
    @Column(name = "report_type", length = 50, nullable = false)
    private ReportType reportType; // SUMMARY, DETAILED, EXECUTIVE

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30, nullable = false)
    private ReportStatus status = ReportStatus.DRAFT; // UC-U5: DRAFT, PUBLISHED

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "generated_by_id")
    private User generatedBy; // Who generated the report

    private Instant generatedAt; // When report was generated

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "published_by_id")
    private User publishedBy; // UC-U5: Who published the report (only auditors)

    private Instant publishedAt; // When report was published

    @Column(columnDefinition = "TEXT")
    private String summary; // Report summary

    // UC-U5: Report artifact (PDF/Excel)
    @OneToOne(mappedBy = "auditReport", cascade = CascadeType.ALL)
    private AuditReportArtifact artifact;
}

