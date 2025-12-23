package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.risk.dto.RiskControlEffectivenessDto;
import com.smartgrc.backend.app.risk.dto.RiskEffectivenessSummaryDto;
import com.smartgrc.backend.app.risk.entity.Risk;
import com.smartgrc.backend.app.risk.repository.RiskRepository;
import com.smartgrc.backend.app.risk.service.RiskEffectivenessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RiskEffectivenessServiceImpl implements RiskEffectivenessService {

    private final RiskRepository riskRepository;

    @Override
    public RiskEffectivenessSummaryDto getEffectivenessSummary(Long riskId) {

        Risk risk = riskRepository.findById(riskId)
                .orElseThrow(() -> new IllegalArgumentException("Risk not found: " + riskId));

        risk.computeResidualScore();

        List<RiskControlEffectivenessDto> controls = risk.getRelatedControls()
                .stream()
                .map(this::toDto)
                .toList();

        int avgEffectiveness = controls.isEmpty()
                ? 0
                : (int) controls.stream()
                .mapToInt(RiskControlEffectivenessDto::getEffectivenessScore)
                .average()
                .orElse(0);

        return RiskEffectivenessSummaryDto.builder()
                .riskId(risk.getId())
                .riskCode(risk.getCode())
                .inherentScore(risk.getInherentScore())
                .inherentRating(risk.getInherentRating())
                .residualScore(risk.getResidualScore())
                .residualRating(risk.getResidualRating())
                .averageControlEffectiveness(avgEffectiveness)
                .controls(controls)
                .build();
    }

    private RiskControlEffectivenessDto toDto(Control c) {
        return RiskControlEffectivenessDto.builder()
                .controlId(c.getId())
                .controlCode(c.getCode())
                .controlName(c.getName())
                .effectivenessScore(c.getEffectivenessScore())
                .build();
    }
}
