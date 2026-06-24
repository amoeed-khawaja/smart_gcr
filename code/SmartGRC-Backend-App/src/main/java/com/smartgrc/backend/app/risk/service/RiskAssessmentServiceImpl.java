package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.risk.dto.RiskAssessmentResponse;
import com.smartgrc.backend.app.risk.dto.RiskMatrixConfigResponse;
import com.smartgrc.backend.app.risk.entity.*;
import com.smartgrc.backend.app.risk.repository.RiskAssessmentRepository;
import com.smartgrc.backend.app.risk.repository.RiskMatrixConfigRepository;
import com.smartgrc.backend.app.risk.repository.RiskRepository;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * UC-R3: Implementation of risk assessment service with configurable matrix.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class RiskAssessmentServiceImpl implements RiskAssessmentService {

    private final RiskAssessmentRepository assessmentRepository;
    private final RiskMatrixConfigRepository matrixConfigRepository;
    private final RiskRepository riskRepository;
    private final UserRepository userRepository;

    @Override
    public RiskAssessmentResponse recordInherentAssessment(Long riskId, Integer likelihood, Integer impact, String notes, Long assessedById) {
        Risk risk = riskRepository.findById(riskId)
                .orElseThrow(() -> new EntityNotFoundException("Risk not found"));

        User assessor = assessedById != null
                ? userRepository.findById(assessedById)
                        .orElseThrow(() -> new EntityNotFoundException("Assessor not found"))
                : null;

        // Get active matrix config
        RiskMatrixConfig matrixConfig = matrixConfigRepository.findByIsActiveTrue()
                .orElseGet(this::createDefaultMatrixConfig);

        // Calculate score and rating using matrix config
        int score = likelihood * impact;
        String rating = calculateRating(score, matrixConfig);

        // Calculate heatmap position (X = impact, Y = likelihood)
        int heatmapX = impact;
        int heatmapY = likelihood;

        // Create assessment record
        RiskAssessment assessment = RiskAssessment.builder()
                .risk(risk)
                .assessmentType(AssessmentType.INHERENT)
                .assessedBy(assessor)
                .likelihood(likelihood)
                .impact(impact)
                .score(score)
                .rating(rating)
                .heatmapX(heatmapX)
                .heatmapY(heatmapY)
                .methodologyVersion(matrixConfig.getVersion())
                .notes(notes)
                .matrixConfigSnapshot(matrixConfig.getName() + " " + matrixConfig.getVersion())
                .assessedAt(Instant.now())
                .build();

        RiskAssessment saved = assessmentRepository.save(assessment);

        // Update risk with new assessment (but keep old assessments)
        risk.setLikelihood(likelihood);
        risk.setImpact(impact);
        risk.computeInherentScore(); // This will update inherentScore and inherentRating
        riskRepository.save(risk);

        return toResponse(saved);
    }

    @Override
    public RiskAssessmentResponse recordResidualAssessment(Long riskId, Integer likelihood, Integer impact, String notes, Long assessedById) {
        Risk risk = riskRepository.findById(riskId)
                .orElseThrow(() -> new EntityNotFoundException("Risk not found"));

        // UC-R5: Precondition - Inherent assessment must exist
        if (risk.getInherentScore() == null) {
            throw new IllegalArgumentException("Inherent assessment must exist before recording residual assessment. Please record inherent assessment first.");
        }

        // UC-R5: Precondition - Mitigations should be linked
        if (risk.getMitigations() == null || risk.getMitigations().isEmpty()) {
            throw new IllegalArgumentException("Mitigations must be linked before recording residual assessment. Please link mitigations first.");
        }

        User assessor = assessedById != null
                ? userRepository.findById(assessedById)
                        .orElseThrow(() -> new EntityNotFoundException("Assessor not found"))
                : null;

        // Get active matrix config
        RiskMatrixConfig matrixConfig = matrixConfigRepository.findByIsActiveTrue()
                .orElseGet(this::createDefaultMatrixConfig);

        // Calculate score and rating using matrix config
        int score = likelihood * impact;
        String rating = calculateRating(score, matrixConfig);

        // Calculate heatmap position (X = impact, Y = likelihood)
        int heatmapX = impact;
        int heatmapY = likelihood;

        // Create assessment record
        RiskAssessment assessment = RiskAssessment.builder()
                .risk(risk)
                .assessmentType(AssessmentType.RESIDUAL)
                .assessedBy(assessor)
                .likelihood(likelihood)
                .impact(impact)
                .score(score)
                .rating(rating)
                .heatmapX(heatmapX)
                .heatmapY(heatmapY)
                .methodologyVersion(matrixConfig.getVersion())
                .notes(notes)
                .matrixConfigSnapshot(matrixConfig.getName() + " " + matrixConfig.getVersion())
                .assessedAt(Instant.now())
                .build();

        RiskAssessment saved = assessmentRepository.save(assessment);

        // Update risk with new residual assessment
        // Note: We update likelihood/impact for residual, but could have separate fields
        // For now, we'll store residual score separately
        risk.setLikelihood(likelihood);
        risk.setImpact(impact);
        risk.computeResidualScore(); // This will update residualScore and residualRating
        riskRepository.save(risk);

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RiskAssessmentResponse> getAssessmentHistory(Long riskId, AssessmentType type) {
        List<RiskAssessment> assessments = assessmentRepository.findByRiskIdAndAssessmentTypeOrderByAssessedAtDesc(riskId, type);
        return assessments.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RiskAssessmentResponse> getAllAssessmentHistory(Long riskId) {
        List<RiskAssessment> assessments = assessmentRepository.findByRiskIdOrderByAssessedAtDesc(riskId);
        return assessments.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public RiskMatrixConfigResponse getActiveMatrixConfig() {
        RiskMatrixConfig config = matrixConfigRepository.findByIsActiveTrue()
                .orElseGet(this::createDefaultMatrixConfig);
        return toConfigResponse(config);
    }

    @Override
    public RiskMatrixConfigResponse createMatrixConfig(RiskMatrixConfigResponse request) {
        // Deactivate all existing configs if this one should be active
        if (request.getIsActive() != null && request.getIsActive()) {
            matrixConfigRepository.findAll().forEach(c -> {
                c.setIsActive(false);
                matrixConfigRepository.save(c);
            });
        }

        RiskMatrixConfig config = RiskMatrixConfig.builder()
                .name(request.getName())
                .version(request.getVersion())
                .isActive(request.getIsActive() != null ? request.getIsActive() : false)
                .likelihoodScaleMin(request.getLikelihoodScaleMin() != null ? request.getLikelihoodScaleMin() : 1)
                .likelihoodScaleMax(request.getLikelihoodScaleMax() != null ? request.getLikelihoodScaleMax() : 5)
                .impactScaleMin(request.getImpactScaleMin() != null ? request.getImpactScaleMin() : 1)
                .impactScaleMax(request.getImpactScaleMax() != null ? request.getImpactScaleMax() : 5)
                .criticalThresholdMin(request.getCriticalThresholdMin() != null ? request.getCriticalThresholdMin() : 20)
                .highThresholdMin(request.getHighThresholdMin() != null ? request.getHighThresholdMin() : 12)
                .mediumThresholdMin(request.getMediumThresholdMin() != null ? request.getMediumThresholdMin() : 6)
                .matrixDefinition(request.getMatrixDefinition())
                .description(request.getDescription())
                .build();

        RiskMatrixConfig saved = matrixConfigRepository.save(config);
        return toConfigResponse(saved);
    }

    @Override
    public RiskMatrixConfigResponse updateMatrixConfig(Long id, RiskMatrixConfigResponse request) {
        RiskMatrixConfig config = matrixConfigRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Matrix config not found"));

        // Deactivate all existing configs if this one should be active
        if (request.getIsActive() != null && request.getIsActive() && !config.getIsActive()) {
            matrixConfigRepository.findAll().forEach(c -> {
                c.setIsActive(false);
                matrixConfigRepository.save(c);
            });
        }

        if (request.getName() != null) config.setName(request.getName());
        if (request.getVersion() != null) config.setVersion(request.getVersion());
        if (request.getIsActive() != null) config.setIsActive(request.getIsActive());
        if (request.getLikelihoodScaleMin() != null) config.setLikelihoodScaleMin(request.getLikelihoodScaleMin());
        if (request.getLikelihoodScaleMax() != null) config.setLikelihoodScaleMax(request.getLikelihoodScaleMax());
        if (request.getImpactScaleMin() != null) config.setImpactScaleMin(request.getImpactScaleMin());
        if (request.getImpactScaleMax() != null) config.setImpactScaleMax(request.getImpactScaleMax());
        if (request.getCriticalThresholdMin() != null) config.setCriticalThresholdMin(request.getCriticalThresholdMin());
        if (request.getHighThresholdMin() != null) config.setHighThresholdMin(request.getHighThresholdMin());
        if (request.getMediumThresholdMin() != null) config.setMediumThresholdMin(request.getMediumThresholdMin());
        if (request.getMatrixDefinition() != null) config.setMatrixDefinition(request.getMatrixDefinition());
        if (request.getDescription() != null) config.setDescription(request.getDescription());

        RiskMatrixConfig saved = matrixConfigRepository.save(config);
        return toConfigResponse(saved);
    }

    @Override
    public void setActiveMatrixConfig(Long id) {
        // Deactivate all
        matrixConfigRepository.findAll().forEach(c -> {
            c.setIsActive(false);
            matrixConfigRepository.save(c);
        });

        // Activate selected
        RiskMatrixConfig config = matrixConfigRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Matrix config not found"));
        config.setIsActive(true);
        matrixConfigRepository.save(config);
    }

    private String calculateRating(int score, RiskMatrixConfig config) {
        if (score >= config.getCriticalThresholdMin()) {
            return "Critical";
        } else if (score >= config.getHighThresholdMin()) {
            return "High";
        } else if (score >= config.getMediumThresholdMin()) {
            return "Medium";
        } else {
            return "Low";
        }
    }

    private RiskMatrixConfig createDefaultMatrixConfig() {
        // Create default 5x5 matrix if none exists
        Optional<RiskMatrixConfig> existing = matrixConfigRepository.findByIsActiveTrue();
        if (existing.isPresent()) {
            return existing.get();
        }

        RiskMatrixConfig defaultConfig = RiskMatrixConfig.builder()
                .name("Default 5x5 Matrix")
                .version("v1.0")
                .isActive(true)
                .likelihoodScaleMin(1)
                .likelihoodScaleMax(5)
                .impactScaleMin(1)
                .impactScaleMax(5)
                .criticalThresholdMin(20)
                .highThresholdMin(12)
                .mediumThresholdMin(6)
                .description("Default risk matrix: 5x5 scale, score = likelihood × impact")
                .build();

        return matrixConfigRepository.save(defaultConfig);
    }

    private RiskAssessmentResponse toResponse(RiskAssessment assessment) {
        return RiskAssessmentResponse.builder()
                .id(assessment.getId())
                .riskId(assessment.getRisk().getId())
                .assessmentType(assessment.getAssessmentType())
                .assessedById(assessment.getAssessedBy() != null ? assessment.getAssessedBy().getId() : null)
                .assessedByName(assessment.getAssessedBy() != null ? assessment.getAssessedBy().getUsername() : null)
                .likelihood(assessment.getLikelihood())
                .impact(assessment.getImpact())
                .score(assessment.getScore())
                .rating(assessment.getRating())
                .heatmapX(assessment.getHeatmapX())
                .heatmapY(assessment.getHeatmapY())
                .methodologyVersion(assessment.getMethodologyVersion())
                .notes(assessment.getNotes())
                .matrixConfigSnapshot(assessment.getMatrixConfigSnapshot())
                .assessedAt(assessment.getAssessedAt())
                .build();
    }

    private RiskMatrixConfigResponse toConfigResponse(RiskMatrixConfig config) {
        return RiskMatrixConfigResponse.builder()
                .id(config.getId())
                .name(config.getName())
                .version(config.getVersion())
                .isActive(config.getIsActive())
                .likelihoodScaleMin(config.getLikelihoodScaleMin())
                .likelihoodScaleMax(config.getLikelihoodScaleMax())
                .impactScaleMin(config.getImpactScaleMin())
                .impactScaleMax(config.getImpactScaleMax())
                .criticalThresholdMin(config.getCriticalThresholdMin())
                .highThresholdMin(config.getHighThresholdMin())
                .mediumThresholdMin(config.getMediumThresholdMin())
                .matrixDefinition(config.getMatrixDefinition())
                .description(config.getDescription())
                .build();
    }
}

