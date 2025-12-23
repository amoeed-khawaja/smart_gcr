package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.risk.dto.TreatmentPlanRequest;
import com.smartgrc.backend.app.risk.dto.TreatmentPlanResponse;
import com.smartgrc.backend.app.risk.entity.Risk;
import com.smartgrc.backend.app.risk.entity.RiskTreatmentPlan;
import com.smartgrc.backend.app.risk.entity.TreatmentStatus;
import com.smartgrc.backend.app.risk.repository.RiskRepository;
import com.smartgrc.backend.app.risk.repository.RiskTreatmentPlanRepository;
import com.smartgrc.backend.app.user.repository.UserRepository; // adjust
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class RiskTreatmentPlanServiceImpl implements RiskTreatmentPlanService {

    private final RiskRepository riskRepository;
    private final RiskTreatmentPlanRepository planRepository;
    private final UserRepository userRepository;

    @Override
    public TreatmentPlanResponse create(Long riskId, TreatmentPlanRequest req) {
        Risk risk = riskRepository.findById(riskId)
                .orElseThrow(() -> new EntityNotFoundException("Risk not found: " + riskId));

        var assignedTo = (req.assignedToId() == null) ? null :
                userRepository.findById(req.assignedToId())
                        .orElseThrow(() -> new EntityNotFoundException("User not found: " + req.assignedToId()));

        RiskTreatmentPlan plan = RiskTreatmentPlan.builder()
                .risk(risk)
                .title(req.title())
                .description(req.description())
                .assignedTo(assignedTo)
                .startDate(req.startDate())
                .dueDate(req.dueDate())
                .status(req.status() == null ? TreatmentStatus.NOT_STARTED : req.status())
                .remarks(req.remarks())
                .build();

        planRepository.save(plan);

        return toResponse(plan);
    }

    @Override
    public TreatmentPlanResponse update(Long planId, TreatmentPlanRequest req) {
        RiskTreatmentPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new EntityNotFoundException("Treatment plan not found: " + planId));

        if (req.title() != null) plan.setTitle(req.title());
        if (req.description() != null) plan.setDescription(req.description());
        if (req.startDate() != null) plan.setStartDate(req.startDate());
        if (req.dueDate() != null) plan.setDueDate(req.dueDate());
        if (req.remarks() != null) plan.setRemarks(req.remarks());
        if (req.status() != null) plan.setStatus(req.status());

        if (req.assignedToId() != null) {
            var user = userRepository.findById(req.assignedToId())
                    .orElseThrow(() -> new EntityNotFoundException("User not found: " + req.assignedToId()));
            plan.setAssignedTo(user);
        }

        return toResponse(plan);
    }

    @Override
    public void delete(Long planId) {
        if (!planRepository.existsById(planId)) {
            throw new EntityNotFoundException("Treatment plan not found: " + planId);
        }
        planRepository.deleteById(planId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TreatmentPlanResponse> listByRisk(Long riskId) {
        return planRepository.findByRiskIdOrderByDueDateAsc(riskId)
                .stream().map(this::toResponse).toList();
    }

    private TreatmentPlanResponse toResponse(RiskTreatmentPlan p) {
        return new TreatmentPlanResponse(
                p.getId(),
                p.getRisk().getId(),
                p.getTitle(),
                p.getDescription(),
                p.getAssignedTo() == null ? null : p.getAssignedTo().getId(),
                p.getAssignedTo() == null ? null : p.getAssignedTo().getUsername(),
                p.getStartDate(),
                p.getDueDate(),
                p.getStatus(),
                p.getRemarks()
        );
    }
}
