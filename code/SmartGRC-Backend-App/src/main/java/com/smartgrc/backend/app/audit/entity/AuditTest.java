package com.smartgrc.backend.app.audit.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * UC-U3: Test results per control.
 */
@Entity
@Table(name = "audit_tests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditTest extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "audit_control_id", nullable = false)
    private AuditControl auditControl;

    @Column(nullable = false, length = 200)
    private String testName; // Test name/description

    @Column(columnDefinition = "TEXT")
    private String testProcedure; // What was tested

    @Column(name = "sample_size")
    private Integer sampleSize; // UC-U1: Sample size tested

    @Enumerated(EnumType.STRING)
    @Column(name = "test_result", length = 30, nullable = false)
    private TestResult testResult; // PASS, FAIL, PARTIAL

    @Column(columnDefinition = "TEXT")
    private String testResultDetails; // Detailed test results

    @Column(length = 2000)
    private String evidence; // Evidence references (URLs, file paths)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tested_by_id")
    private User testedBy; // Who performed the test

    private Instant testedAt; // When test was performed

    @Column(name = "evidence_unavailable")
    private Boolean evidenceUnavailable = false; // UC-U3: Evidence unavailable flag

    @Column(length = 1000)
    private String followUpNotes; // UC-U3: Follow-up notes if evidence unavailable

    // UC-U3: Link to findings if test failed
    @OneToMany(mappedBy = "auditTest", cascade = CascadeType.ALL)
    private Set<AuditFinding> findings = new HashSet<>();
}

