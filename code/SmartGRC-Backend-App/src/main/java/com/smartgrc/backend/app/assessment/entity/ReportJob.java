package com.smartgrc.backend.app.assessment.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * UC-M5: Report generation job.
 */
@Entity
@Table(name = "report_jobs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportJob extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name; // Report name

    @Enumerated(EnumType.STRING)
    @Column(name = "report_type", length = 50, nullable = false)
    private ReportType reportType; // COMPLIANCE_POSTURE, GAP_ANALYSIS, EXCEPTION_SUMMARY

    @Column(name = "program_id")
    private Long programId; // Filter by program

    @Column(name = "standard_id")
    private Long standardId; // Filter by standard

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30, nullable = false)
    private JobStatus status = JobStatus.PENDING; // PENDING, PROCESSING, COMPLETED, FAILED

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requested_by_id")
    private User requestedBy;

    private Instant requestedAt;

    private Instant completedAt;

    @Column(columnDefinition = "TEXT")
    private String errorMessage; // Error message if failed

    @OneToOne(mappedBy = "reportJob", cascade = CascadeType.ALL)
    private ReportArtifact artifact; // Generated report artifact
}

