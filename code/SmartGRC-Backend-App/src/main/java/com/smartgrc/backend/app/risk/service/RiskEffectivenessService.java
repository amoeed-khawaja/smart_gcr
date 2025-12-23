package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.risk.dto.RiskEffectivenessSummaryDto;

public interface RiskEffectivenessService {

    RiskEffectivenessSummaryDto getEffectivenessSummary(Long riskId);
}
