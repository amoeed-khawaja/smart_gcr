package com.smartgrc.backend.app.assessment.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * UC-M3: Evidence for assessment items (files, URLs, logs).
 */
@Entity
@Table(name = "evidence")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Evidence extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assessment_item_id", nullable = false)
    private AssessmentItem assessmentItem;

    @Column(nullable = false, length = 200)
    private String name; // Evidence name/title

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "evidence_type", length = 50, nullable = false)
    private EvidenceType evidenceType; // FILE, URL, SCREENSHOT, LOG, OTHER

    // For file uploads
    @Column(length = 500)
    private String filePath; // Stored file path

    @Column(length = 100)
    private String fileName; // Original file name

    @Column(length = 50)
    private String fileType; // MIME type

    private Long fileSize; // File size in bytes

    // For URL links
    @Column(length = 1000)
    private String url; // URL link

    @Column(name = "url_reachable")
    private Boolean urlReachable; // UC-M3: Whether URL is reachable (validation)

    @Column(name = "url_validation_warning")
    private String urlValidationWarning; // UC-M3: Warning if URL unreachable

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by_id")
    private User uploadedBy;

    private Instant uploadedAt;

    // UC-M3: Evidence tags
    @ManyToMany
    @JoinTable(
            name = "evidence_tags",
            joinColumns = @JoinColumn(name = "evidence_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<EvidenceTag> tags = new HashSet<>();

    @Column(name = "is_validated")
    private Boolean isValidated = false; // Whether evidence has been validated
}

