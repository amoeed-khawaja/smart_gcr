package com.smartgrc.backend.app.assessment.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

/**
 * UC-M3: Tags for categorizing evidence.
 */
@Entity
@Table(name = "evidence_tags")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EvidenceTag extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name; // Tag name (e.g., "Policy", "Procedure", "Screenshot", "Audit Log")

    @Column(length = 500)
    private String description;

    @Column(length = 50)
    private String color; // Color code for UI display (e.g., "#FF5733")

    @ManyToMany(mappedBy = "tags")
    private Set<Evidence> evidences = new HashSet<>();
}

