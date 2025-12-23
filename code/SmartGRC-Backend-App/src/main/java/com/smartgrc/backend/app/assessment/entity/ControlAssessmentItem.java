package com.smartgrc.backend.app.assessment.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.control.entity.Control;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "control_assessment_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ControlAssessmentItem extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Parent assessment
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assessment_id", nullable = false)
    private ControlAssessment assessment;

    // The control being assessed
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "control_id", nullable = false)
    private Control control;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ControlAssessmentItemStatus status = ControlAssessmentItemStatus.NOT_ASSESSED;

    // 0–100 score for this control in this assessment
    private Integer score;

    @Column(length = 2000)
    private String comments;

    @Column(length = 1000)
    private String evidenceLinks;

    private LocalDate lastReviewedDate;
    private LocalDate nextReviewDate;

    // Option C: Exception handling at item level
    private Boolean exceptionApproved;

    @Column(length = 1000)
    private String exceptionReason;

    private LocalDate exceptionUntil;
}
