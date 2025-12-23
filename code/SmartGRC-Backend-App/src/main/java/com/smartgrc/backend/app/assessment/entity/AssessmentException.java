package com.smartgrc.backend.app.assessment.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "assessment_exceptions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssessmentException extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assessment_item_id", nullable = false)
    private AssessmentItem assessmentItem;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 2000)
    private String justification;

    @Column(length = 2000)
    private String mitigationPlan;

    private LocalDate targetDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ExceptionStatus status = ExceptionStatus.OPEN;
}
