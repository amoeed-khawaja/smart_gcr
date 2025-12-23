package com.smartgrc.backend.app.risk.entity;

import com.smartgrc.backend.app.common.model.BaseEntity;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "risk_reviews")
@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
public class RiskReview extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // which risk is reviewed
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "risk_id")
    private Risk risk;

    // who reviewed
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reviewer_id")
    private User reviewer;

    private LocalDate reviewDate;

    @Column(columnDefinition = "TEXT")
    private String comments;

    // snapshot at time of review (helps analytics + audit)
    private Integer inherentScoreSnapshot;
    private Integer residualScoreSnapshot;
    private String inherentRatingSnapshot;
    private String residualRatingSnapshot;

    // recommended changes (optional)
    private Integer recommendedLikelihood;
    private Integer recommendedImpact;


    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private ReviewDecision decision;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private RiskStatus recommendedStatus;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private TreatmentStatus recommendedTreatmentStatus;

    private LocalDate nextReviewDate;

    // if true -> service applied changes into Risk (record what happened)
    private Boolean appliedToRisk;
}
