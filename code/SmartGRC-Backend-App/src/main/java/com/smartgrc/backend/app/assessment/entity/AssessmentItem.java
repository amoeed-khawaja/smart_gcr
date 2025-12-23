package com.smartgrc.backend.app.assessment.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.standard.entity.StandardRequirement;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "assessment_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssessmentItem extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Parent
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assessment_id", nullable = false)
    private Assessment assessment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requirement_id", nullable = false)
    private StandardRequirement requirement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "control_id")
    private Control control;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private ComplianceLevel complianceLevel = ComplianceLevel.NOT_ASSESSED;

    @Column(length = 2000)
    private String evidence;

    @Column(length = 2000)
    private String comments;
}
