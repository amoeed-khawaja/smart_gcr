package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.risk.dto.RiskTreatmentRequest;
import com.smartgrc.backend.app.risk.dto.RiskTreatmentResponse;
import com.smartgrc.backend.app.risk.entity.Risk;
import com.smartgrc.backend.app.risk.repository.RiskRepository;
import com.smartgrc.backend.app.risk.service.RiskTreatmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class RiskTreatmentServiceImpl implements RiskTreatmentService {

    private final RiskRepository riskRepository;

    @Override
    public RiskTreatmentResponse updateTreatment(Long riskId, RiskTreatmentRequest request) {

        Risk risk = riskRepository.findById(riskId)
                .orElseThrow(() -> new IllegalArgumentException("Risk not found: " + riskId));

        risk.setTreatmentPlan(request.getTreatmentPlan());
        risk.setTreatmentDueDate(request.getTreatmentDueDate());
        risk.setTreatmentStatus(request.getTreatmentStatus());

        // Optional: recompute residual score if controls exist
        risk.computeResidualScore();

        riskRepository.save(risk);

        return toResponse(risk);
    }

    @Override
    @Transactional(readOnly = true)
    public RiskTreatmentResponse getTreatment(Long riskId) {

        Risk risk = riskRepository.findById(riskId)
                .orElseThrow(() -> new IllegalArgumentException("Risk not found: " + riskId));

        return toResponse(risk);
    }

    private RiskTreatmentResponse toResponse(Risk risk) {
        return RiskTreatmentResponse.builder()
                .riskId(risk.getId())
                .code(risk.getCode())
                .treatmentPlan(risk.getTreatmentPlan())
                .treatmentDueDate(risk.getTreatmentDueDate())
                .treatmentStatus(risk.getTreatmentStatus())
                .build();
    }
}
