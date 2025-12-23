package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.common.dto.PagedResponse;
import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.control.repository.ControlRepository;
import com.smartgrc.backend.app.policy.dto.PolicyRiskSummary;
import com.smartgrc.backend.app.policy.entity.Policy;
import com.smartgrc.backend.app.risk.dto.RiskRequest;
import com.smartgrc.backend.app.risk.dto.RiskResponse;
import com.smartgrc.backend.app.risk.dto.RiskSearchRequest;
import com.smartgrc.backend.app.risk.entity.*;
import com.smartgrc.backend.app.risk.repository.RiskRepository;
import com.smartgrc.backend.app.risk.spec.RiskSpecification;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class RiskServiceImpl implements RiskService {

    private final RiskRepository riskRepository;
    private final UserRepository userRepository;
    private final ControlRepository controlRepository;

    @Override
    public RiskResponse create(RiskRequest request) {
        Risk risk = new Risk();

        // basic fields
        risk.setCode(request.getCode());
        risk.setTitle(request.getTitle());
        risk.setDescription(request.getDescription());
        risk.setCategory(request.getCategory());
        risk.setType(request.getType());
        risk.setStatus(request.getStatus() != null ? request.getStatus() : RiskStatus.OPEN);

        risk.setLikelihood(request.getLikelihood());
        risk.setImpact(request.getImpact());

        // ownership
        if (request.getOwnerId() != null) {
            User owner = userRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new IllegalArgumentException("Owner not found"));
            risk.setOwner(owner);
        }
        if (request.getReviewerId() != null) {
            User reviewer = userRepository.findById(request.getReviewerId())
                    .orElseThrow(() -> new IllegalArgumentException("Reviewer not found"));
            risk.setReviewer(reviewer);
        }

        // controls
        List<Control> controls = resolveControls(request.getControlIds());
        risk.setRelatedControls(controls);

        // treatment
        applyTreatment(risk,
                request.getTreatmentPlan(),
                request.getTreatmentDueDate(),
                request.getTreatmentStatus());

        // scores
        computeInherentScore(risk);
        computeResidualScore(risk);

        Risk saved = riskRepository.save(risk);
        return toResponse(saved);
    }

    @Override
    public RiskResponse update(Long id, RiskRequest request) {
        Risk risk = getRiskOrThrow(id);

        if (request.getTitle() != null) risk.setTitle(request.getTitle());
        if (request.getDescription() != null) risk.setDescription(request.getDescription());
        if (request.getCategory() != null) risk.setCategory(request.getCategory());
        if (request.getType() != null) risk.setType(request.getType());
        if (request.getStatus() != null) risk.setStatus(request.getStatus());

        if (request.getLikelihood() != null) risk.setLikelihood(request.getLikelihood());
        if (request.getImpact() != null) risk.setImpact(request.getImpact());

        if (request.getOwnerId() != null) {
            User owner = userRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new IllegalArgumentException("Owner not found"));
            risk.setOwner(owner);
        }
        if (request.getReviewerId() != null) {
            User reviewer = userRepository.findById(request.getReviewerId())
                    .orElseThrow(() -> new IllegalArgumentException("Reviewer not found"));
            risk.setReviewer(reviewer);
        }

        if (request.getControlIds() != null) {
            List<Control> controls = resolveControls(request.getControlIds());
            risk.setRelatedControls(controls);
        }

        applyTreatment(risk,
                request.getTreatmentPlan(),
                request.getTreatmentDueDate(),
                request.getTreatmentStatus());

        computeInherentScore(risk);
        computeResidualScore(risk);

        Risk saved = riskRepository.save(risk);
        return toResponse(saved);
    }


    @Override
    public RiskResponse updateAssessment(Long id, Integer likelihood, Integer impact) {
        Risk risk = getRiskOrThrow(id);
        if (likelihood != null) risk.setLikelihood(likelihood);
        if (impact != null) risk.setImpact(impact);

        computeInherentScore(risk);
        computeResidualScore(risk);

        return toResponse(riskRepository.save(risk));
    }

    @Override
    public RiskResponse updateControls(Long id, List<Long> controlIds) {
        Risk risk = getRiskOrThrow(id);
        List<Control> controls = resolveControls(controlIds);
        risk.setRelatedControls(controls);

        computeResidualScore(risk);
        return toResponse(riskRepository.save(risk));
    }

    @Override
    public RiskResponse updateTreatment(Long id, String plan, LocalDate dueDate, TreatmentStatus status) {
        Risk risk = getRiskOrThrow(id);
        applyTreatment(risk, plan, dueDate, status);
        return toResponse(riskRepository.save(risk));
    }

    @Override
    public RiskResponse updateStatus(Long id, RiskStatus status) {
        Risk risk = getRiskOrThrow(id);
        risk.setStatus(status);
        return toResponse(riskRepository.save(risk));
    }

    @Override
    @Transactional(readOnly = true)
    public RiskResponse getById(Long id) {
        return toResponse(getRiskOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<RiskResponse> search(RiskSearchRequest req, int page, int size) {
        Specification<Risk> spec = RiskSpecification.build(req);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Risk> result = riskRepository.findAll(spec, pageable);

        List<RiskResponse> content = result.getContent().stream()
                .map(this::toResponse)
                .toList();

        return PagedResponse.<RiskResponse>builder()
                .content(content)
                .page(result.getNumber())
                .size(result.getSize())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .last(result.isLast())
                .build();
    }

    // ------------------------------------------------------------------------
    // Helper methods
    // ------------------------------------------------------------------------

    private Risk getRiskOrThrow(Long id) {
        return riskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Risk not found: " + id));
    }

    private List<Control> resolveControls(List<Long> controlIds) {
        if (controlIds == null || controlIds.isEmpty()) {
            return Collections.emptyList();
        }
        return controlRepository.findAllById(controlIds);
    }

    private void applyTreatment(Risk risk, String plan, LocalDate dueDate, TreatmentStatus status) {
        if (plan != null) risk.setTreatmentPlan(plan);
        if (dueDate != null) risk.setTreatmentDueDate(dueDate);
        if (status != null) {
            risk.setTreatmentStatus(status);
        } else if (risk.getTreatmentStatus() == null) {
            risk.setTreatmentStatus(TreatmentStatus.NOT_STARTED);
        }
    }

    private void computeInherentScore(Risk risk) {
        Integer likelihood = risk.getLikelihood();
        Integer impact = risk.getImpact();
        if (likelihood == null || impact == null) {
            risk.setInherentScore(null);
            risk.setInherentRating(null);
            return;
        }
        int score = likelihood * impact;
        risk.setInherentScore(score);
        risk.setInherentRating(computeRating(score));
    }

    private void computeResidualScore(Risk risk) {
        if (risk.getInherentScore() == null) {
            risk.setResidualScore(null);
            risk.setResidualRating(null);
            return;
        }

        List<Control> controls = risk.getRelatedControls();
        if (controls == null || controls.isEmpty()) {
            risk.setResidualScore(risk.getInherentScore());
            risk.setResidualRating(risk.getInherentRating());
            return;
        }

        int avgEffectiveness = (int) controls.stream()
                .mapToInt(c -> c.getEffectivenessScore() != null ? c.getEffectivenessScore() : 0)
                .average()
                .orElse(0);

        int reduction = avgEffectiveness / 20; // 0..5
        int score = Math.max(1, risk.getInherentScore() - reduction);

        risk.setResidualScore(score);
        risk.setResidualRating(computeRating(score));
    }

    private String computeRating(int score) {
        if (score >= 20) return "Critical";
        if (score >= 12) return "High";
        if (score >= 6)  return "Medium";
        return "Low";
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<RiskResponse> search(RiskSearchRequest request) {

        int page = Math.max(request.getPage(), 0);
        int size = request.getSize() <= 0 ? 20 : request.getSize();

        PageRequest pageable = PageRequest.of(page, size);

        var spec = RiskSpecification.build(request);

        Page<Risk> resultPage = riskRepository.findAll(spec, pageable);

        var content = resultPage.getContent().stream()
                .map(this::toResponse)
                .toList();

        return PagedResponse.<RiskResponse>builder()
                .content(content)
                .page(resultPage.getNumber())
                .size(resultPage.getSize())
                .totalElements(resultPage.getTotalElements())
                .totalPages(resultPage.getTotalPages())
                .last(resultPage.isLast())
                .build();
    }

    private RiskResponse toResponse(Risk risk) {
        return RiskResponse.builder()
                .id(risk.getId())
                .code(risk.getCode())
                .title(risk.getTitle())
                .description(risk.getDescription())
                .categoryTitle(
                        risk.getCategory() != null ? risk.getCategory().getTitle() : null
                )
                .type(risk.getType())
                .status(risk.getStatus())
                .likelihood(risk.getLikelihood())
                .impact(risk.getImpact())
                .inherentScore(risk.getInherentScore())
                .residualScore(risk.getResidualScore())
                .inherentRating(risk.getInherentRating())
                .residualRating(risk.getResidualRating())
                .ownerName(
                        risk.getOwner() != null ? risk.getOwner().getFullName() : null
                )
                .reviewerName(
                        risk.getReviewer() != null ? risk.getReviewer().getFullName() : null
                )
                .treatmentPlan(risk.getTreatmentPlan())
                .treatmentDueDate(risk.getTreatmentDueDate())
                .treatmentStatus(
                        risk.getTreatmentStatus() != null ? risk.getTreatmentStatus().name() : null
                )
                .build();
    }
}