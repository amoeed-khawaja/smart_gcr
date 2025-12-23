package com.smartgrc.backend.app.audit.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "audit_evidence")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditEvidence extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Short description: "User access review report Q1 2025"
    @Column(nullable = false, length = 255)
    private String title;

    @Column(length = 2000)
    private String description;

    // e.g. "DOCUMENT", "SCREENSHOT", "LOG", "CONFIG", "EMAIL"
    @Column(length = 50)
    private String evidenceType;

    // Link/path to evidence (SharePoint/Drive/path/etc.)
    @Column(length = 500)
    private String location;

    private LocalDate receivedDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provided_by_id")
    private User providedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "finding_id", nullable = false)
    private AuditFinding finding;
}
