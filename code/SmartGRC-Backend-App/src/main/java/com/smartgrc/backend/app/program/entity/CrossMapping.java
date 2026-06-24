package com.smartgrc.backend.app.program.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.standard.entity.StandardRequirement;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "cross_mappings", 
       uniqueConstraints = @UniqueConstraint(
           columnNames = {"program_id", "source_requirement_id", "target_requirement_id"}
       ))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrossMapping extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "program_id", nullable = false)
    private Program program;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_requirement_id", nullable = false)
    private StandardRequirement sourceRequirement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_requirement_id", nullable = false)
    private StandardRequirement targetRequirement;

    @Column(length = 500)
    private String mappingType; // e.g., "EQUIVALENT", "SIMILAR", "RELATED", "SUBSET", "SUPERSET"

    @Column(length = 2000)
    private String notes; // Optional notes about the mapping relationship

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true; // Allow soft-delete/preserve history
}

