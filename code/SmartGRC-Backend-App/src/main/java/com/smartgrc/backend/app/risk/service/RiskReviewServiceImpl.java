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

    // UC-R7: Get risks due for review based on rating
    @Override
    @Transactional(readOnly = true)
    public List<com.smartgrc.backend.app.risk.dto.RiskReviewReminderResponse> getRisksDueForReview() {
        LocalDate today = LocalDate.now();
        List<com.smartgrc.backend.app.risk.entity.Risk> allRisks = riskRepository.findAll();
        
        return allRisks.stream()
                .filter(risk -> {
                    // Only include active risks (not closed/archived)
                    if (risk.getStatus() == com.smartgrc.backend.app.risk.entity.RiskStatus.CLOSED ||
                        Boolean.TRUE.equals(risk.getIsArchived())) {
                        return false;
                    }
                    
                    // Must have a rating to determine review frequency
                    if (risk.getResidualRating() == null && risk.getInherentRating() == null) {
                        return false;
                    }
                    
                    // Check if review is due
                    if (risk.getNextReviewDate() != null) {
                        return risk.getNextReviewDate().isBefore(today) || risk.getNextReviewDate().equals(today);
                    }
                    
                    // If no nextReviewDate set, calculate based on rating
                    // Business Rule: Review reminders based on rating
                    String rating = risk.getResidualRating() != null ? risk.getResidualRating() : risk.getInherentRating();
                    LocalDate calculatedReviewDate = calculateNextReviewDate(risk, rating);
                    return calculatedReviewDate != null && (calculatedReviewDate.isBefore(today) || calculatedReviewDate.equals(today));
                })
                .map(risk -> {
                    String rating = risk.getResidualRating() != null ? risk.getResidualRating() : risk.getInherentRating();
                    LocalDate nextReviewDate = risk.getNextReviewDate();
                    
                    // If no nextReviewDate, calculate based on rating
                    if (nextReviewDate == null) {
                        nextReviewDate = calculateNextReviewDate(risk, rating);
                    }
                    
                    // Get last review date
                    LocalDate lastReviewDate = riskReviewRepository.findByRisk_IdOrderByReviewDateDesc(risk.getId())
                            .stream()
                            .findFirst()
                            .map(com.smartgrc.backend.app.risk.entity.RiskReview::getReviewDate)
                            .orElse(null);
                    
                    long daysOverdue = nextReviewDate != null ? 
                            java.time.temporal.ChronoUnit.DAYS.between(nextReviewDate, today) : 0;
                    
                    return com.smartgrc.backend.app.risk.dto.RiskReviewReminderResponse.builder()
                            .riskId(risk.getId())
                            .riskCode(risk.getCode())
                            .riskTitle(risk.getTitle())
                            .rating(rating)
                            .nextReviewDate(nextReviewDate)
                            .lastReviewDate(lastReviewDate)
                            .daysOverdue((int) daysOverdue)
                            .ownerName(risk.getOwner() != null ? risk.getOwner().getUsername() : null)
                            .categoryTitle(risk.getCategory() != null ? risk.getCategory().getTitle() : null)
                            .build();
                })
                .sorted((a, b) -> {
                    // Sort by days overdue (most overdue first)
                    int compare = Integer.compare(b.getDaysOverdue(), a.getDaysOverdue());
                    if (compare != 0) return compare;
                    // Then by rating (Critical > High > Medium > Low)
                    return compareRatings(b.getRating(), a.getRating());
                })
                .toList();
    }
    
    /**
     * UC-R7: Calculate next review date based on rating.
     * Business Rule: Review reminders based on rating.
     * - Critical: Monthly (1 month)
     * - High: Quarterly (3 months)
     * - Medium: Semi-annually (6 months)
     * - Low: Annually (12 months)
     */
    private LocalDate calculateNextReviewDate(com.smartgrc.backend.app.risk.entity.Risk risk, String rating) {
        if (rating == null) return null;
        
        LocalDate baseDate = risk.getCreatedAt() != null ? 
                risk.getCreatedAt().toLocalDate() : LocalDate.now();
        
        // Get last review date if exists
        LocalDate lastReview = riskReviewRepository.findByRisk_IdOrderByReviewDateDesc(risk.getId())
                .stream()
                .findFirst()
                .map(com.smartgrc.backend.app.risk.entity.RiskReview::getReviewDate)
                .orElse(null);
        
        if (lastReview != null) {
            baseDate = lastReview;
        }
        
        int monthsToAdd = switch (rating.toUpperCase()) {
            case "CRITICAL" -> 1; // Monthly
            case "HIGH" -> 3; // Quarterly
            case "MEDIUM" -> 6; // Semi-annually
            case "LOW" -> 12; // Annually
            default -> 6; // Default to semi-annually
        };
        
        return baseDate.plusMonths(monthsToAdd);
    }
    
    private int compareRatings(String rating1, String rating2) {
        java.util.Map<String, Integer> ratingOrder = java.util.Map.of(
                "CRITICAL", 4,
                "HIGH", 3,
                "MEDIUM", 2,
                "LOW", 1
        );
        int order1 = ratingOrder.getOrDefault(rating1 != null ? rating1.toUpperCase() : "", 0);
        int order2 = ratingOrder.getOrDefault(rating2 != null ? rating2.toUpperCase() : "", 0);
        return Integer.compare(order1, order2);
    }
}
