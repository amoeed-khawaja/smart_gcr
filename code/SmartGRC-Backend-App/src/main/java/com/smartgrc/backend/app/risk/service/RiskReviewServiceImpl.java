package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.risk.dto.RiskReviewRequest;
import com.smartgrc.backend.app.risk.dto.RiskReviewResponse;
import com.smartgrc.backend.app.risk.entity.Risk;
import com.smartgrc.backend.app.risk.entity.RiskReview;
import com.smartgrc.backend.app.risk.repository.RiskRepository;
import com.smartgrc.backend.app.risk.repository.RiskReviewRepository;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class RiskReviewServiceImpl implements RiskReviewService {

    private final RiskRepository riskRepository;
    private final RiskReviewRepository riskReviewRepository;
    private final UserRepository userRepository;

    @Override
    public RiskReviewResponse createReview(Long riskId, RiskReviewRequest req) {

        Risk risk = riskRepository.findById(riskId)
                .orElseThrow(() -> new IllegalArgumentException("Risk not found: " + riskId));

        User reviewer = userRepository.findById(req.getReviewerId())
                .orElseThrow(() -> new IllegalArgumentException("Reviewer not found: " + req.getReviewerId()));

        // snapshot current risk scoring
        RiskReview review = RiskReview.builder()
                .risk(risk)
                .reviewer(reviewer)
                .reviewDate(req.getReviewDate() != null ? req.getReviewDate() : LocalDate.now())
                .decision(req.getDecision())
                .comments(req.getComments())
                .inherentScoreSnapshot(risk.getInherentScore())
                .residualScoreSnapshot(risk.getResidualScore())
                .inherentRatingSnapshot(risk.getInherentRating())
                .residualRatingSnapshot(risk.getResidualRating())
                .recommendedLikelihood(req.getRecommendedLikelihood())
                .recommendedImpact(req.getRecommendedImpact())
                .recommendedStatus(req.getRecommendedStatus())
                .recommendedTreatmentStatus(req.getRecommendedTreatmentStatus())
                .nextReviewDate(req.getNextReviewDate())
                .appliedToRisk(Boolean.FALSE)
                .build();

        // apply recommendations (optional)
        if (Boolean.TRUE.equals(req.getApplyToRisk())) {

            if (req.getRecommendedLikelihood() != null) risk.setLikelihood(req.getRecommendedLikelihood());
            if (req.getRecommendedImpact() != null) risk.setImpact(req.getRecommendedImpact());

            // recompute scoring if likelihood/impact changed
            risk.computeInherentScore();
            risk.computeResidualScore();

            if (req.getRecommendedStatus() != null) risk.setStatus(req.getRecommendedStatus());
            if (req.getRecommendedTreatmentStatus() != null) risk.setTreatmentStatus(req.getRecommendedTreatmentStatus());

            // if you want: set reviewer field on risk
            risk.setReviewer(reviewer);

            riskRepository.save(risk);
            review.setAppliedToRisk(Boolean.TRUE);
        }

        RiskReview saved = riskReviewRepository.save(review);

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RiskReviewResponse> getReviewsForRisk(Long riskId) {
        return riskReviewRepository.findByRisk_IdOrderByReviewDateDesc(riskId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private RiskReviewResponse toResponse(RiskReview r) {
        return RiskReviewResponse.builder()
                .id(r.getId())
                .riskId(r.getRisk().getId())
                .reviewerId(r.getReviewer().getId())
                .reviewerName(r.getReviewer().getFullName())
                .reviewDate(r.getReviewDate())
                .decision(r.getDecision())
                .comments(r.getComments())
                .inherentScoreSnapshot(r.getInherentScoreSnapshot())
                .residualScoreSnapshot(r.getResidualScoreSnapshot())
                .inherentRatingSnapshot(r.getInherentRatingSnapshot())
                .residualRatingSnapshot(r.getResidualRatingSnapshot())
                .recommendedLikelihood(r.getRecommendedLikelihood())
                .recommendedImpact(r.getRecommendedImpact())
                .recommendedStatus(r.getRecommendedStatus())
                .recommendedTreatmentStatus(r.getRecommendedTreatmentStatus())
                .nextReviewDate(r.getNextReviewDate())
                .appliedToRisk(r.getAppliedToRisk())
                .build();
    }
}
